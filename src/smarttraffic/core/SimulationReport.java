package smarttraffic.core;

import smarttraffic.model.Intersection;

/**
 * Laporan statistik hasil satu sesi simulasi (BR-10, FR-10).
 * Menerapkan Encapsulation: seluruh atribut private diakses melalui getter.
 */
public class SimulationReport {
    private String sessionId;
    private String startTime;
    private int totalDurationSec;
    private double avgQueueLength;
    private double avgWaitTimeSec;
    private int passedVehicles;
    private int preemptionCount;
    private int totalOverflow;

    public SimulationReport() {
    }

    public SimulationReport(String sessionId, String startTime, int totalDurationSec,
                            double avgQueueLength, double avgWaitTimeSec,
                            int passedVehicles, int preemptionCount, int totalOverflow) {
        this.sessionId = sessionId;
        this.startTime = startTime;
        this.totalDurationSec = totalDurationSec;
        this.avgQueueLength = avgQueueLength;
        this.avgWaitTimeSec = avgWaitTimeSec;
        this.passedVehicles = passedVehicles;
        this.preemptionCount = preemptionCount;
        this.totalOverflow = totalOverflow;
    }

    /**
     * Menghitung dan mengisi statistik laporan dari objek Simulation.
     */
    public void generate(Simulation sim) {
        this.sessionId = sim.getId();
        this.startTime = sim.getStartTime();
        this.totalDurationSec = sim.getElapsedSec();
        this.avgQueueLength = sim.getAverageQueueLength();
        this.avgWaitTimeSec = sim.getAverageWaitTimeSec();
        this.passedVehicles = sim.getPassedVehicles();
        this.preemptionCount = sim.getController().getPreemptionCount();
        Intersection intersection = sim.getIntersection();
        this.totalOverflow = intersection != null ? intersection.getTotalOverflow() : 0;
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getStartTime() {
        return startTime;
    }

    public int getTotalDurationSec() {
        return totalDurationSec;
    }

    public double getAvgQueueLength() {
        return avgQueueLength;
    }

    public double getAvgWaitTimeSec() {
        return avgWaitTimeSec;
    }

    public int getPassedVehicles() {
        return passedVehicles;
    }

    public int getPreemptionCount() {
        return preemptionCount;
    }

    public int getTotalOverflow() {
        return totalOverflow;
    }

    public String toSummaryText() {
        return String.format(
                "Session ID          : %s%n" +
                "Waktu Mulai         : %s%n" +
                "Total Durasi        : %d detik%n" +
                "Rata-rata Antrean   : %.2f kendaraan%n" +
                "Rata-rata Tunggu    : %.2f detik%n" +
                "Kendaraan Lewat     : %d%n" +
                "Jumlah Preemption   : %d%n" +
                "Total Overflow      : %d",
                sessionId, startTime, totalDurationSec,
                avgQueueLength, avgWaitTimeSec,
                passedVehicles, preemptionCount, totalOverflow
        );
    }
}
