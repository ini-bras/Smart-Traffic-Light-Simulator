package smarttraffic.core;

/**
 * Merepresentasikan aktor Operator Lalu Lintas yang mengendalikan simulasi (Bab 2.2 & 3.1).
 */
public class Operator {
    private final String name;
    private SimulationReport lastViewedReport;

    public Operator(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public SimulationReport getLastViewedReport() {
        return lastViewedReport;
    }

    public void setConfig(Simulation sim, int baseSec, int minSec, int maxSec) {
        sim.configure(baseSec, minSec, maxSec);
    }

    public void startSim(Simulation sim) {
        sim.start();
    }

    public void pauseSim(Simulation sim) {
        sim.pause();
    }

    public SimulationReport stopSim(Simulation sim) {
        return sim.stop();
    }

    public void setManualDuration(SignalController ctrl, int seconds) {
        ctrl.setManualDuration(seconds, ctrl.getSimulation());
    }

    public void setManualDuration(SignalController ctrl, int seconds, Simulation sim) {
        ctrl.setManualDuration(seconds, sim);
    }

    public void viewReport(SimulationReport report) {
        this.lastViewedReport = report;
    }
}
