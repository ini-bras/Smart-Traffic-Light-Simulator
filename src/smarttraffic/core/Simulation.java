package smarttraffic.core;

import smarttraffic.model.Car;
import smarttraffic.model.EmergencyRequest;
import smarttraffic.model.EmergencyVehicle;
import smarttraffic.model.Intersection;
import smarttraffic.model.Lane;
import smarttraffic.model.Motorcycle;
import smarttraffic.model.TrafficLight;
import smarttraffic.model.Truck;
import smarttraffic.model.Vehicle;
import smarttraffic.repository.HistoryRepository;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * Kelas utama pengelola sesi simulasi lampu lalu lintas adaptif.
 * Menerapkan Composition dengan Intersection dan berinteraksi dengan SignalController,
 * SimulationReport, serta HistoryRepository.
 */
public class Simulation {
    public static final String STATUS_IDLE = "IDLE";
    public static final String STATUS_RUNNING = "RUNNING";
    public static final String STATUS_PAUSED = "PAUSED";
    public static final String STATUS_STOPPED = "STOPPED";

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String id;
    private String status;
    private int baseGreenSec;
    private int minGreenSec;
    private int maxGreenSec;
    private int elapsedSec;

    private final Intersection intersection;
    private final SignalController controller;
    private final HistoryRepository historyRepository;
    private final Random random;

    private String startTime;
    private int vehicleCounter;
    private int passedVehicles;
    private double totalWaitTimePassed;
    private long cumulativeQueueSamples;
    private int sampleCount;
    private String lastErrorMessage;
    private final List<String> eventLogs;

    public Simulation(HistoryRepository historyRepository) {
        this.id = generateSessionId();
        this.status = STATUS_IDLE;
        this.baseGreenSec = 10;
        this.minGreenSec = 5;
        this.maxGreenSec = 30;
        this.elapsedSec = 0;

        this.intersection = new Intersection();
        this.controller = new SignalController(intersection);
        this.controller.bindSimulation(this);
        this.historyRepository = historyRepository;
        this.random = new Random();
        this.eventLogs = new ArrayList<>();
        this.startTime = "-";
    }

    private String generateSessionId() {
        return "SIM-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    public String getId() {
        return id;
    }

    public String getStatus() {
        return status;
    }

    public int getBaseGreenSec() {
        return baseGreenSec;
    }

    public int getMinGreenSec() {
        return minGreenSec;
    }

    public int getMaxGreenSec() {
        return maxGreenSec;
    }

    public int getElapsedSec() {
        return elapsedSec;
    }

    public String getStartTime() {
        return startTime;
    }

    public Intersection getIntersection() {
        return intersection;
    }

    public SignalController getController() {
        return controller;
    }

    public HistoryRepository getHistoryRepository() {
        return historyRepository;
    }

    public int getPassedVehicles() {
        return passedVehicles;
    }

    public double getAverageQueueLength() {
        if (sampleCount == 0) {
            return 0.0;
        }
        return (double) cumulativeQueueSamples / sampleCount;
    }

    public double getAverageWaitTimeSec() {
        if (passedVehicles == 0) {
            return 0.0;
        }
        return totalWaitTimePassed / passedVehicles;
    }

    public String getLastErrorMessage() {
        return lastErrorMessage;
    }

    public List<String> getEventLogs() {
        return Collections.unmodifiableList(eventLogs);
    }

    public void configure(int baseSec, int minSec, int maxSec) {
        if (minSec <= 0 || maxSec <= 0 || baseSec <= 0) {
            throw new IllegalArgumentException("Semua durasi harus bernilai lebih dari 0 detik.");
        }
        if (minSec > maxSec) {
            throw new IllegalArgumentException("Durasi minimum tidak boleh lebih besar dari durasi maksimum.");
        }
        if (baseSec < minSec || baseSec > maxSec) {
            throw new IllegalArgumentException("Durasi dasar harus berada di antara min dan max.");
        }
        this.baseGreenSec = baseSec;
        this.minGreenSec = minSec;
        this.maxGreenSec = maxSec;
        log(String.format("Konfigurasi diperbarui: dasar=%d dtk, min=%d dtk, max=%d dtk.",
                baseGreenSec, minGreenSec, maxGreenSec));
    }

    public void start() {
        if (STATUS_RUNNING.equals(status)) {
            return;
        }
        if (STATUS_IDLE.equals(status) || STATUS_STOPPED.equals(status)) {
            resetSessionState();
            startTime = LocalDateTime.now().format(TIME_FMT);
            log("Simulasi dimulai (ID: " + id + ").");
            controller.initializeFirstPhase(this);
        } else if (STATUS_PAUSED.equals(status)) {
            log("Simulasi dilanjutkan.");
        }
        status = STATUS_RUNNING;
    }

    public void pause() {
        if (STATUS_RUNNING.equals(status)) {
            status = STATUS_PAUSED;
            log("Simulasi dijeda pada detik ke-" + elapsedSec + ".");
        }
    }

    public SimulationReport stop() {
        status = STATUS_STOPPED;
        SimulationReport report = new SimulationReport();
        report.generate(this);
        lastErrorMessage = null;

        if (historyRepository != null) {
            try {
                historyRepository.save(report);
                log("Simulasi dihentikan. Laporan disimpan ke " + historyRepository.getFilePath() + ".");
            } catch (IOException e) {
                lastErrorMessage = "Gagal menyimpan riwayat simulasi: " + e.getMessage();
                log("ERROR (IOException): " + lastErrorMessage);
            }
        } else {
            log("Simulasi dihentikan.");
        }
        return report;
    }

    /**
     * Menjalankan 1 langkah simulasi (1 detik).
     */
    public void step() {
        if (!STATUS_RUNNING.equals(status)) {
            return;
        }

        elapsedSec++;

        // 1. Bangkitkan kendaraan acak ke lajur (FR-03)
        generateVehicles();

        // 2. Tambah waktu tunggu untuk semua kendaraan yang sedang mengantre
        for (Lane lane : intersection.getLanes()) {
            lane.incrementWaitTimes(1.0);
        }

        // 3. Jika lampu aktif HIJAU, kendaraan terdepan melintas
        TrafficLight activeLight = controller.getActiveLight();
        if (activeLight != null && activeLight.isGreen()) {
            Lane activeLane = intersection.getLaneByDirection(activeLight.getDirection());
            if (activeLane != null) {
                Vehicle passed = activeLane.removeVehicle();
                if (passed != null) {
                    passedVehicles++;
                    totalWaitTimePassed += passed.getWaitTimeSec();
                }
            }
        }

        // 4. Catat sampel rata-rata panjang antrean per lajur
        cumulativeQueueSamples += intersection.getTotalQueueLength();
        sampleCount += intersection.getLanes().size();

        // 5. Perbarui timer lampu dan tangani pergantian fase / darurat
        controller.tickController();
    }

    /**
     * Membangkitkan kendaraan secara acak (Car, Motorcycle, Truck, EmergencyVehicle).
     */
    public void generateVehicles() {
        for (Lane lane : intersection.getLanes()) {
            // Probabilitas 35% kendaraan datang per lajur per detik
            if (random.nextDouble() < 0.35) {
                Vehicle vehicle = createRandomVehicle(lane.getDirection());
                boolean added = lane.addVehicle(vehicle);
                if (!added) {
                    log("OVERFLOW di lajur " + lane.getDirection() + " (kapasitas penuh: " + lane.getCapacity() + ").");
                } else if (vehicle instanceof EmergencyVehicle) {
                    EmergencyVehicle ev = (EmergencyVehicle) vehicle;
                    EmergencyRequest req = ev.createRequest();
                    log("Kendaraan darurat (" + ev.getId() + ") terdeteksi di lajur " + lane.getDirection() + ".");
                    controller.handleEmergency(req);
                }
            }
        }
    }

    /**
     * Mengirim kendaraan darurat secara manual ke arah tertentu untuk keperluan pengujian/demo.
     */
    public EmergencyVehicle dispatchEmergencyVehicle(String direction) {
        Lane lane = intersection.getLaneByDirection(direction);
        if (lane == null) {
            throw new IllegalArgumentException("Arah tidak valid: " + direction);
        }
        vehicleCounter++;
        EmergencyVehicle ev = new EmergencyVehicle("EMG-" + vehicleCounter, lane.getDirection(), System.currentTimeMillis());
        boolean added = lane.addVehicle(ev);
        if (!added) {
            log("OVERFLOW: Kendaraan darurat " + ev.getId() + " gagal masuk lajur " + lane.getDirection() + " karena penuh.");
            return null;
        }
        EmergencyRequest req = ev.createRequest();
        log("Kendaraan darurat (" + ev.getId() + ") dikirim ke lajur " + lane.getDirection() + ".");
        controller.handleEmergency(req);
        return ev;
    }

    private Vehicle createRandomVehicle(String direction) {
        vehicleCounter++;
        double roll = random.nextDouble();
        if (roll < 0.03) {
            return new EmergencyVehicle("EMG-" + vehicleCounter, direction, System.currentTimeMillis());
        } else if (roll < 0.48) {
            return new Motorcycle("MTR-" + vehicleCounter);
        } else if (roll < 0.85) {
            return new Car("CAR-" + vehicleCounter);
        } else {
            return new Truck("TRK-" + vehicleCounter);
        }
    }

    private void resetSessionState() {
        this.id = generateSessionId();
        this.elapsedSec = 0;
        this.vehicleCounter = 0;
        this.passedVehicles = 0;
        this.totalWaitTimePassed = 0.0;
        this.cumulativeQueueSamples = 0;
        this.sampleCount = 0;
        this.lastErrorMessage = null;
        this.eventLogs.clear();
        this.intersection.reset();
        this.controller.reset();
    }

    public void log(String message) {
        String entry = String.format("[%03ds] %s", elapsedSec, message);
        eventLogs.add(entry);
        if (eventLogs.size() > 200) {
            eventLogs.remove(0);
        }
    }
}
