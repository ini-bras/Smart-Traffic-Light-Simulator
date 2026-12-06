package smarttraffic.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Merepresentasikan satu lajur persimpangan yang menampung antrean Vehicle (Aggregation).
 * Menerapkan BR-04 (skor antrean via polymorphism getWeight()) dan BR-05 (kapasitas & overflow).
 */
public class Lane {
    public static final int DEFAULT_CAPACITY = 15;

    private final String direction;
    private final int capacity;
    private final List<Vehicle> queue;
    private int overflowCount;

    public Lane(String direction) {
        this(direction, DEFAULT_CAPACITY);
    }

    public Lane(String direction, int capacity) {
        this.direction = direction;
        this.capacity = Math.max(1, capacity);
        this.queue = new ArrayList<>();
        this.overflowCount = 0;
    }

    public String getDirection() {
        return direction;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getOverflowCount() {
        return overflowCount;
    }

    public List<Vehicle> getQueue() {
        return Collections.unmodifiableList(queue);
    }

    /**
     * Menambahkan kendaraan ke antrean. Jika lajur penuh, dicatat sebagai overflow (BR-05).
     */
    public boolean addVehicle(Vehicle v) {
        if (v == null) {
            return false;
        }
        if (queue.size() >= capacity) {
            overflowCount++;
            return false;
        }
        queue.add(v);
        return true;
    }

    /**
     * Mengeluarkan kendaraan terdepan dari antrean saat lampu hijau.
     */
    public Vehicle removeVehicle() {
        if (queue.isEmpty()) {
            return null;
        }
        return queue.remove(0);
    }

    public int getQueueLength() {
        return queue.size();
    }

    public double getDensity() {
        return (double) queue.size() / capacity;
    }

    /**
     * Menghitung skor antrean dengan menjumlahkan bobot tiap kendaraan secara polimorfik (BR-04).
     */
    public double getQueueScore() {
        double score = 0.0;
        for (Vehicle v : queue) {
            score += v.getWeight();
        }
        return score;
    }

    public boolean hasEmergencyVehicle() {
        for (Vehicle v : queue) {
            if (v instanceof EmergencyVehicle) {
                return true;
            }
        }
        return false;
    }

    public void incrementWaitTimes(double seconds) {
        for (Vehicle v : queue) {
            v.addWaitTime(seconds);
        }
    }

    public int countByType(Class<? extends Vehicle> type) {
        int count = 0;
        for (Vehicle v : queue) {
            if (type.isInstance(v)) {
                count++;
            }
        }
        return count;
    }

    public void reset() {
        queue.clear();
        overflowCount = 0;
    }
}
