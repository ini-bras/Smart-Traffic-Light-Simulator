package smarttraffic.core;

import smarttraffic.model.EmergencyRequest;
import smarttraffic.model.Intersection;
import smarttraffic.model.Lane;
import smarttraffic.model.Sensor;
import smarttraffic.model.TrafficLight;

import java.util.Comparator;
import java.util.PriorityQueue;

/**
 * Mengatur siklus lampu lalu lintas adaptif dan preemption kendaraan darurat.
 * Menerapkan BR-02, BR-03, BR-04, BR-06, BR-07, BR-08, BR-09.
 */
public class SignalController {
    private static final double ADAPTIVE_ALPHA = 1.0;

    private final Intersection intersection;
    private TrafficLight activeLight;
    private int preemptionCount;

    private int activeIndex;
    private Simulation simulation;
    private final PriorityQueue<EmergencyRequest> emergencyQueue;
    private EmergencyRequest activeEmergency;

    public SignalController(Intersection intersection) {
        this.intersection = intersection;
        this.preemptionCount = 0;
        this.activeIndex = 0;
        this.emergencyQueue = new PriorityQueue<>(Comparator.comparingLong(EmergencyRequest::getDetectedAt));
        this.activeEmergency = null;
    }

    public void bindSimulation(Simulation simulation) {
        this.simulation = simulation;
    }

    public Simulation getSimulation() {
        return simulation;
    }

    public Intersection getIntersection() {
        return intersection;
    }

    public TrafficLight getActiveLight() {
        return activeLight;
    }

    public int getPreemptionCount() {
        return preemptionCount;
    }

    public EmergencyRequest getActiveEmergency() {
        return activeEmergency;
    }

    public int getPendingEmergencyCount() {
        return emergencyQueue.size();
    }

    public void reset() {
        preemptionCount = 0;
        activeIndex = 0;
        activeLight = null;
        emergencyQueue.clear();
        activeEmergency = null;
    }

    /**
     * Memulai fase awal pada arah pertama (Utara).
     */
    public void initializeFirstPhase(Simulation sim) {
        this.simulation = sim;
        for (TrafficLight light : intersection.getLights()) {
            light.setRed();
        }
        activeIndex = 0;
        Lane firstLane = intersection.getLanes().get(activeIndex);
        int greenDuration = calculateGreenDuration(firstLane, sim);
        activeLight = intersection.getLights().get(activeIndex);
        activeLight.setGreen(greenDuration);
        sim.log("Fase awal: " + activeLight.getDirection() + " HIJAU selama " + greenDuration + " dtk.");
    }

    /**
     * Menghitung durasi lampu hijau adaptif berdasarkan skor antrean sensor (BR-03, BR-04).
     * Rumus: clamp(baseGreenSec + round(a * skorAntrean), minGreenSec, maxGreenSec)
     */
    public int calculateGreenDuration(Lane lane, Simulation sim) {
        Sensor sensor = intersection.getSensorByDirection(lane.getDirection());
        double queueScore = sensor != null ? sensor.getQueueScore() : lane.getQueueScore();
        int rawDuration = sim.getBaseGreenSec() + (int) Math.round(ADAPTIVE_ALPHA * queueScore);
        return Math.max(sim.getMinGreenSec(), Math.min(sim.getMaxGreenSec(), rawDuration));
    }

    /**
     * Mengganti fase lampu: menyelesaikan lampu aktif (kuning -> merah) lalu menyalakan fase berikutnya
     * atau fase arah kendaraan darurat jika ada antrean EmergencyRequest (BR-02, BR-06, BR-07).
     */
    public void switchPhase() {
        if (simulation == null) {
            return;
        }
        if (activeLight == null) {
            initializeFirstPhase(simulation);
            return;
        }

        // Jika masih HIJAU, transisi ke KUNING terlebih dahulu (BR-02 & BR-06)
        if (activeLight.isGreen()) {
            activeLight.setYellow();
            simulation.log("Lampu " + activeLight.getDirection() + " -> KUNING (" + activeLight.getRemainingSec() + " dtk).");
            return;
        }

        // Jika KUNING selesai, ubah ke MERAH lalu aktifkan arah berikutnya
        if (activeLight.isYellow()) {
            activeLight.setRed();
            simulation.log("Lampu " + activeLight.getDirection() + " -> MERAH.");
        }

        // Pastikan semua lampu MERAH sebelum menyalakan satu lampu HIJAU (BR-02)
        for (TrafficLight light : intersection.getLights()) {
            light.setRed();
        }

        // Periksa apakah ada EmergencyRequest prioritas (detectedAt paling awal, BR-07)
        if (!emergencyQueue.isEmpty()) {
            EmergencyRequest nextReq = emergencyQueue.poll();
            int emergencyIndex = intersection.getIndexByDirection(nextReq.getDirection());
            if (emergencyIndex >= 0) {
                activeIndex = emergencyIndex;
                activeEmergency = nextReq;
                Lane emergencyLane = intersection.getLanes().get(activeIndex);
                int duration = calculateGreenDuration(emergencyLane, simulation);
                activeLight = intersection.getLights().get(activeIndex);
                activeLight.setGreen(duration);
                preemptionCount++;
                simulation.log("PREEMPTION #" + preemptionCount + ": Arah " + activeLight.getDirection()
                        + " HIJAU (" + duration + " dtk) untuk kendaraan darurat.");
                return;
            }
        }

        // Kembali ke siklus normal (Utara -> Timur -> Selatan -> Barat)
        activeEmergency = null;
        activeIndex = (activeIndex + 1) % intersection.getLights().size();
        Lane nextLane = intersection.getLanes().get(activeIndex);
        Sensor nextSensor = intersection.getSensors().get(activeIndex);
        int nextDuration = calculateGreenDuration(nextLane, simulation);
        activeLight = intersection.getLights().get(activeIndex);
        activeLight.setGreen(nextDuration);
        simulation.log(String.format("Fase adaptif: %s HIJAU %d dtk (antrean=%d, skor=%.1f).",
                activeLight.getDirection(), nextDuration, nextSensor.countVehicles(), nextSensor.getQueueScore()));
    }

    /**
     * Menangani permintaan prioritas kendaraan darurat (BR-06, BR-07, BR-09).
     */
    public void handleEmergency(EmergencyRequest req) {
        if (req == null) {
            return;
        }

        // Jika arah darurat sudah aktif HIJAU, tidak perlu memutus fase aktif
        if (activeLight != null && activeLight.isGreen()
                && activeLight.getDirection().equalsIgnoreCase(req.getDirection())) {
            if (activeEmergency == null) {
                activeEmergency = req;
                preemptionCount++;
                if (simulation != null) {
                    simulation.log("PREEMPTION #" + preemptionCount + ": Kendaraan darurat di arah aktif "
                            + req.getDirection() + " diprioritaskan.");
                }
            }
            return;
        }

        // Hindari duplikasi request untuk arah yang sama yang sudah mengantre
        boolean alreadyQueued = false;
        for (EmergencyRequest existing : emergencyQueue) {
            if (existing.getDirection().equalsIgnoreCase(req.getDirection())) {
                alreadyQueued = true;
                break;
            }
        }
        if (!alreadyQueued) {
            emergencyQueue.add(req);
            if (simulation != null) {
                simulation.log("Permintaan darurat diterima dari arah " + req.getDirection()
                        + " (detectedAt=" + req.getDetectedAt() + ").");
            }
        }

        // Jika tidak sedang melayani darurat lain dan lampu aktif masih HIJAU,
        // segera selesaikan fase aktif (HIJAU -> KUNING -> MERAH) sesuai BR-06
        if (activeEmergency == null && activeLight != null && activeLight.isGreen()) {
            switchPhase();
        }
    }

    /**
     * Dipanggil setiap 1 detik simulasi untuk memperbarui status lampu dan pergantian fase.
     */
    public void tickController() {
        if (activeLight == null) {
            return;
        }

        // Jika sedang dalam mode preemption dan kendaraan darurat sudah melewati persimpangan (Activity Diagram 3.5.2)
        if (activeEmergency != null && activeLight.isGreen()) {
            Lane activeLane = intersection.getLaneByDirection(activeLight.getDirection());
            if (activeLane != null && !activeLane.hasEmergencyVehicle()) {
                if (simulation != null) {
                    simulation.log("Kendaraan darurat di arah " + activeLight.getDirection()
                            + " telah lewat. Kembali ke siklus normal.");
                }
                activeEmergency = null;
                switchPhase();
                return;
            }
        }

        activeLight.tick();

        if (activeLight.getRemainingSec() <= 0) {
            if (activeEmergency != null && activeLight.isGreen()) {
                Lane activeLane = intersection.getLaneByDirection(activeLight.getDirection());
                if (activeLane != null && activeLane.hasEmergencyVehicle()) {
                    // Perpanjang sementara agar kendaraan darurat bisa melintas
                    activeLight.setGreen(Math.min(5, simulation != null ? simulation.getMinGreenSec() : 5));
                    return;
                }
                activeEmergency = null;
            }
            switchPhase();
        }
    }

    /**
     * Mengubah durasi lampu hijau aktif secara manual dengan validasi batas min-max (BR-08, FR-04).
     */
    public void setManualDuration(int sec, Simulation sim) {
        if (sim == null) {
            throw new IllegalStateException("Simulasi belum terhubung.");
        }
        if (sec < sim.getMinGreenSec() || sec > sim.getMaxGreenSec()) {
            throw new IllegalArgumentException(
                    "Durasi manual harus berada dalam rentang "
                            + sim.getMinGreenSec() + " - " + sim.getMaxGreenSec() + " detik (BR-08).");
        }
        if (activeLight == null || !activeLight.isGreen()) {
            throw new IllegalStateException("Durasi manual hanya dapat diterapkan saat lampu aktif berwarna HIJAU.");
        }
        activeLight.setGreen(sec);
        sim.log("Operator mengubah durasi HIJAU arah " + activeLight.getDirection() + " menjadi " + sec + " dtk.");
    }
}
