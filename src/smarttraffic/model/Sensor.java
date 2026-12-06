package smarttraffic.model;

/**
 * Sensor simulasi yang mengukur jumlah kendaraan dan skor antrean pada sebuah Lane.
 */
public class Sensor {
    private final Lane lane;

    public Sensor(Lane lane) {
        this.lane = lane;
    }

    public Lane getLane() {
        return lane;
    }

    public int countVehicles() {
        return lane.getQueueLength();
    }

    public double getQueueScore() {
        return lane.getQueueScore();
    }
}
