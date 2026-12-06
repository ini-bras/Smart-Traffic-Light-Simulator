package smarttraffic.model;

/**
 * Subclass EmergencyVehicle yang mewarisi Vehicle (Inheritance),
 * meng-override getWeight() (Polymorphism), dan dapat membuat EmergencyRequest.
 */
public class EmergencyVehicle extends Vehicle {
    private final long detectedAt;
    private final String direction;

    public EmergencyVehicle(String id, String direction) {
        this(id, direction, System.currentTimeMillis());
    }

    public EmergencyVehicle(String id, String direction, long detectedAt) {
        super(id);
        this.direction = direction;
        this.detectedAt = detectedAt;
    }

    public long getDetectedAt() {
        return detectedAt;
    }

    public String getDirection() {
        return direction;
    }

    @Override
    public double getWeight() {
        return 3.0;
    }

    @Override
    public String getTypeName() {
        return "Darurat";
    }

    public EmergencyRequest createRequest() {
        return new EmergencyRequest(direction, detectedAt);
    }
}
