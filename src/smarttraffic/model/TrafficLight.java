package smarttraffic.model;

/**
 * Merepresentasikan lampu lalu lintas pada satu arah persimpangan (BR-01, BR-02).
 * Menerapkan Encapsulation: atribut private diakses melalui method.
 */
public class TrafficLight {
    public static final String COLOR_RED = "RED";
    public static final String COLOR_YELLOW = "YELLOW";
    public static final String COLOR_GREEN = "GREEN";
    public static final int DEFAULT_YELLOW_SEC = 2;

    private final String direction;
    private String color;
    private int remainingSec;

    public TrafficLight(String direction) {
        this.direction = direction;
        this.color = COLOR_RED;
        this.remainingSec = 0;
    }

    public String getDirection() {
        return direction;
    }

    public String getColor() {
        return color;
    }

    public int getRemainingSec() {
        return remainingSec;
    }

    public boolean isGreen() {
        return COLOR_GREEN.equals(color);
    }

    public boolean isYellow() {
        return COLOR_YELLOW.equals(color);
    }

    public boolean isRed() {
        return COLOR_RED.equals(color);
    }

    public void setGreen(int sec) {
        this.color = COLOR_GREEN;
        this.remainingSec = Math.max(0, sec);
    }

    public void setYellow() {
        this.color = COLOR_YELLOW;
        this.remainingSec = DEFAULT_YELLOW_SEC;
    }

    public void setRed() {
        this.color = COLOR_RED;
        this.remainingSec = 0;
    }

    public void tick() {
        if (remainingSec > 0) {
            remainingSec--;
        }
    }

    public String getColorDisplay() {
        switch (color) {
            case COLOR_GREEN:
                return "HIJAU";
            case COLOR_YELLOW:
                return "KUNING";
            default:
                return "MERAH";
        }
    }

    @Override
    public String toString() {
        return direction + " [" + getColorDisplay() + ", sisa=" + remainingSec + "s]";
    }
}
