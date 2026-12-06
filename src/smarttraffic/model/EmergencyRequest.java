package smarttraffic.model;

/**
 * Merepresentasikan permintaan prioritas (preemption) dari kendaraan darurat.
 */
public class EmergencyRequest {
    private final String direction;
    private final long detectedAt;

    public EmergencyRequest(String direction, long detectedAt) {
        this.direction = direction;
        this.detectedAt = detectedAt;
    }

    public String getDirection() {
        return direction;
    }

    public long getDetectedAt() {
        return detectedAt;
    }

    @Override
    public String toString() {
        return "EmergencyRequest{direction='" + direction + "', detectedAt=" + detectedAt + "}";
    }
}
