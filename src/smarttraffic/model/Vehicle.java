package smarttraffic.model;

/**
 * Kelas abstrak Vehicle sebagai dasar semua jenis kendaraan.
 * Menerapkan konsep Abstraction, Encapsulation, dan Polymorphism (via getWeight()).
 */
public abstract class Vehicle {
    protected String id;
    protected double waitTimeSec;

    public Vehicle(String id) {
        this.id = id;
        this.waitTimeSec = 0.0;
    }

    public String getId() {
        return id;
    }

    public double getWaitTimeSec() {
        return waitTimeSec;
    }

    public void addWaitTime(double seconds) {
        if (seconds > 0) {
            this.waitTimeSec += seconds;
        }
    }

    /**
     * Mengembalikan bobot kendaraan untuk perhitungan skor antrean adaptif (BR-04).
     */
    public abstract double getWeight();

    /**
     * Mengembalikan nama jenis kendaraan untuk tampilan status.
     */
    public abstract String getTypeName();

    @Override
    public String toString() {
        return getTypeName() + "[" + id + "]";
    }
}
