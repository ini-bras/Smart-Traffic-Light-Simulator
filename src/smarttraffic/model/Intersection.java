package smarttraffic.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Persimpangan empat arah yang memiliki 4 Lane, 4 TrafficLight, dan 4 Sensor (BR-01).
 * Hubungan Composition dengan Lane dan TrafficLight.
 */
public class Intersection {
    public static final String[] DIRECTIONS = {"Utara", "Timur", "Selatan", "Barat"};

    private final List<Lane> lanes;
    private final List<TrafficLight> lights;
    private final List<Sensor> sensors;

    public Intersection() {
        this(Lane.DEFAULT_CAPACITY);
    }

    public Intersection(int laneCapacity) {
        this.lanes = new ArrayList<>();
        this.lights = new ArrayList<>();
        this.sensors = new ArrayList<>();

        for (String dir : DIRECTIONS) {
            Lane lane = new Lane(dir, laneCapacity);
            TrafficLight light = new TrafficLight(dir);
            Sensor sensor = new Sensor(lane);

            lanes.add(lane);
            lights.add(light);
            sensors.add(sensor);
        }
    }

    public List<Lane> getLanes() {
        return Collections.unmodifiableList(lanes);
    }

    public List<TrafficLight> getLights() {
        return Collections.unmodifiableList(lights);
    }

    public List<Sensor> getSensors() {
        return Collections.unmodifiableList(sensors);
    }

    public Lane getLaneByDirection(String direction) {
        for (Lane lane : lanes) {
            if (lane.getDirection().equalsIgnoreCase(direction)) {
                return lane;
            }
        }
        return null;
    }

    public TrafficLight getLightByDirection(String direction) {
        for (TrafficLight light : lights) {
            if (light.getDirection().equalsIgnoreCase(direction)) {
                return light;
            }
        }
        return null;
    }

    public Sensor getSensorByDirection(String direction) {
        for (Sensor sensor : sensors) {
            if (sensor.getLane().getDirection().equalsIgnoreCase(direction)) {
                return sensor;
            }
        }
        return null;
    }

    public int getIndexByDirection(String direction) {
        for (int i = 0; i < lanes.size(); i++) {
            if (lanes.get(i).getDirection().equalsIgnoreCase(direction)) {
                return i;
            }
        }
        return -1;
    }

    public int getTotalOverflow() {
        int total = 0;
        for (Lane lane : lanes) {
            total += lane.getOverflowCount();
        }
        return total;
    }

    public int getTotalQueueLength() {
        int total = 0;
        for (Lane lane : lanes) {
            total += lane.getQueueLength();
        }
        return total;
    }

    public void reset() {
        for (Lane lane : lanes) {
            lane.reset();
        }
        for (TrafficLight light : lights) {
            light.setRed();
        }
    }
}
