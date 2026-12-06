package smarttraffic.ui;

import smarttraffic.model.Car;
import smarttraffic.model.EmergencyVehicle;
import smarttraffic.model.Lane;
import smarttraffic.model.Motorcycle;
import smarttraffic.model.TrafficLight;
import smarttraffic.model.Truck;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;

/**
 * Panel sederhana untuk menampilkan status satu arah (TrafficLight + Lane).
 * Warna lampu Merah, Kuning, Hijau ditampilkan jelas (NFR-02).
 */
public class LaneStatusPanel extends JPanel {
    private final LightIndicator lightIndicator;
    private final JLabel lblLightState;
    private final JLabel lblQueue;
    private final JLabel lblDensity;
    private final JLabel lblScore;
    private final JLabel lblOverflow;
    private final JLabel lblComposition;

    public LaneStatusPanel(String direction) {
        setLayout(new BorderLayout(10, 6));
        setBorder(BorderFactory.createTitledBorder("Arah " + direction));

        lightIndicator = new LightIndicator();
        add(lightIndicator, BorderLayout.WEST);

        JPanel infoPanel = new JPanel(new GridLayout(6, 1, 2, 2));
        lblLightState = new JLabel("Lampu: MERAH (0 dtk)");
        lblLightState.setFont(lblLightState.getFont().deriveFont(Font.BOLD));
        lblQueue = new JLabel("Antrean: 0 / 15");
        lblDensity = new JLabel("Kepadatan: 0%");
        lblScore = new JLabel("Skor Antrean: 0.0");
        lblOverflow = new JLabel("Overflow: 0");
        lblComposition = new JLabel("Motor: 0 | Mobil: 0 | Truk: 0 | Darurat: 0");

        infoPanel.add(lblLightState);
        infoPanel.add(lblQueue);
        infoPanel.add(lblDensity);
        infoPanel.add(lblScore);
        infoPanel.add(lblOverflow);
        infoPanel.add(lblComposition);

        add(infoPanel, BorderLayout.CENTER);
    }

    public void updateState(TrafficLight light, Lane lane) {
        lightIndicator.setColorState(light.getColor());
        lblLightState.setText("Lampu: " + light.getColorDisplay() + " (" + light.getRemainingSec() + " dtk)");

        lblQueue.setText("Antrean: " + lane.getQueueLength() + " / " + lane.getCapacity());
        lblDensity.setText(String.format("Kepadatan: %.0f%%", lane.getDensity() * 100.0));
        lblScore.setText(String.format("Skor Antrean: %.1f", lane.getQueueScore()));
        lblOverflow.setText("Overflow: " + lane.getOverflowCount());

        int motors = lane.countByType(Motorcycle.class);
        int cars = lane.countByType(Car.class);
        int trucks = lane.countByType(Truck.class);
        int emergencies = lane.countByType(EmergencyVehicle.class);
        lblComposition.setText(String.format("Motor: %d | Mobil: %d | Truk: %d | Darurat: %d",
                motors, cars, trucks, emergencies));
    }

    /**
     * Komponen indikator 3 lampu lalu lintas sederhana (Merah, Kuning, Hijau).
     */
    private static class LightIndicator extends JPanel {
        private String activeColor = TrafficLight.COLOR_RED;

        LightIndicator() {
            setPreferredSize(new Dimension(44, 110));
        }

        void setColorState(String color) {
            this.activeColor = color;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            // Kotak lampu sederhana
            g.setColor(Color.DARK_GRAY);
            g.fillRect(6, 4, 32, 98);
            g.setColor(Color.BLACK);
            g.drawRect(6, 4, 32, 98);

            // Merah
            g.setColor(TrafficLight.COLOR_RED.equals(activeColor) ? Color.RED : new Color(90, 40, 40));
            g.fillOval(11, 10, 22, 22);

            // Kuning
            g.setColor(TrafficLight.COLOR_YELLOW.equals(activeColor) ? Color.YELLOW : new Color(95, 90, 40));
            g.fillOval(11, 41, 22, 22);

            // Hijau
            g.setColor(TrafficLight.COLOR_GREEN.equals(activeColor) ? new Color(0, 190, 0) : new Color(40, 80, 40));
            g.fillOval(11, 72, 22, 22);
        }
    }
}
