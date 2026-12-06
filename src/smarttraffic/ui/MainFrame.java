package smarttraffic.ui;

import smarttraffic.core.Operator;
import smarttraffic.core.Simulation;
import smarttraffic.core.SimulationReport;
import smarttraffic.model.Intersection;
import smarttraffic.model.Lane;
import smarttraffic.model.TrafficLight;
import smarttraffic.repository.HistoryRepository;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Antarmuka desktop sederhana untuk Smart Traffic Light Simulator.
 */
public class MainFrame extends JFrame {
    private final Operator operator;
    private final Simulation simulation;
    private final HistoryRepository historyRepository;
    private final Timer simulationTimer;

    // Konfigurasi
    private final JTextField txtBaseGreen;
    private final JTextField txtMinGreen;
    private final JTextField txtMaxGreen;
    private final JButton btnSaveConfig;

    // Kontrol simulasi
    private final JButton btnStart;
    private final JButton btnPause;
    private final JButton btnStop;
    private final JLabel lblSimStatus;
    private final JLabel lblElapsed;

    // Panel 4 arah
    private final List<LaneStatusPanel> lanePanels;

    // Kontrol manual & darurat
    private final JTextField txtManualDuration;
    private final JButton btnApplyManual;
    private final JComboBox<String> cmbEmergencyDirection;
    private final JButton btnSendEmergency;

    // Statistik real-time & log
    private final JLabel lblPassed;
    private final JLabel lblAvgQueue;
    private final JLabel lblAvgWait;
    private final JLabel lblPreemption;
    private final JLabel lblTotalOverflow;
    private final JTextArea txtLog;

    // Tab Riwayat
    private final DefaultTableModel historyTableModel;
    private final JTable historyTable;
    private List<SimulationReport> loadedHistory;

    public MainFrame() {
        super("Smart Traffic Light Simulator");

        this.historyRepository = new HistoryRepository("simulation_history.csv");
        this.simulation = new Simulation(historyRepository);
        this.operator = new Operator("Operator Lalu Lintas");
        this.lanePanels = new ArrayList<>();
        this.loadedHistory = new ArrayList<>();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 680);
        setMinimumSize(new java.awt.Dimension(860, 600));
        setLocationRelativeTo(null);

        // Inisialisasi komponen konfigurasi & kontrol
        txtBaseGreen = new JTextField(String.valueOf(simulation.getBaseGreenSec()), 4);
        txtMinGreen = new JTextField(String.valueOf(simulation.getMinGreenSec()), 4);
        txtMaxGreen = new JTextField(String.valueOf(simulation.getMaxGreenSec()), 4);
        btnSaveConfig = new JButton("Simpan Konfigurasi");

        btnStart = new JButton("Mulai");
        btnPause = new JButton("Jeda");
        btnStop = new JButton("Berhenti");
        lblSimStatus = new JLabel("Status: IDLE");
        lblSimStatus.setFont(lblSimStatus.getFont().deriveFont(Font.BOLD));
        lblElapsed = new JLabel("Waktu: 0 dtk");

        txtManualDuration = new JTextField("10", 4);
        btnApplyManual = new JButton("Terapkan");
        cmbEmergencyDirection = new JComboBox<>(Intersection.DIRECTIONS);
        btnSendEmergency = new JButton("Kirim Kendaraan Darurat");

        lblPassed = new JLabel("Kendaraan Lewat: 0");
        lblAvgQueue = new JLabel("Rata-rata Antrean: 0.00");
        lblAvgWait = new JLabel("Rata-rata Tunggu: 0.00 dtk");
        lblPreemption = new JLabel("Preemption: 0");
        lblTotalOverflow = new JLabel("Total Overflow: 0");

        txtLog = new JTextArea(7, 40);
        txtLog.setEditable(false);
        txtLog.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        String[] columns = {
                "Session ID", "Waktu Mulai", "Durasi (dtk)",
                "Rata2 Antrean", "Rata2 Tunggu (dtk)",
                "Lewat", "Preemption", "Overflow"
        };
        historyTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        historyTable = new JTable(historyTableModel);
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Susun tab
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Simulasi", buildSimulationTab());
        tabbedPane.addTab("Statistik & Riwayat", buildHistoryTab());
        add(tabbedPane, BorderLayout.CENTER);

        // Timer 1 detik per langkah simulasi (NFR-01)
        simulationTimer = new Timer(1000, e -> {
            simulation.step();
            refreshUI();
        });

        bindActions();
        refreshUI();
        loadHistoryTable();
    }

    private JPanel buildSimulationTab() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Bagian atas: Konfigurasi + Kontrol Simulasi
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 4, 4));

        JPanel configPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        configPanel.setBorder(BorderFactory.createTitledBorder("Konfigurasi Persimpangan (UC-01)"));
        configPanel.add(new JLabel("Durasi Dasar (dtk):"));
        configPanel.add(txtBaseGreen);
        configPanel.add(new JLabel("Min (dtk):"));
        configPanel.add(txtMinGreen);
        configPanel.add(new JLabel("Max (dtk):"));
        configPanel.add(txtMaxGreen);
        configPanel.add(btnSaveConfig);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        controlPanel.setBorder(BorderFactory.createTitledBorder("Kontrol Simulasi (UC-02)"));
        controlPanel.add(btnStart);
        controlPanel.add(btnPause);
        controlPanel.add(btnStop);
        controlPanel.add(new JLabel("   |   "));
        controlPanel.add(lblSimStatus);
        controlPanel.add(new JLabel("   |   "));
        controlPanel.add(lblElapsed);

        topPanel.add(configPanel);
        topPanel.add(controlPanel);
        root.add(topPanel, BorderLayout.NORTH);

        // Bagian tengah: 4 Arah Persimpangan (2x2)
        JPanel lanesGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        for (String dir : Intersection.DIRECTIONS) {
            LaneStatusPanel panel = new LaneStatusPanel(dir);
            lanePanels.add(panel);
            lanesGrid.add(panel);
        }
        root.add(lanesGrid, BorderLayout.CENTER);

        // Bagian kanan: Kontrol Manual, Kendaraan Darurat, & Statistik Ringkas
        JPanel rightPanel = new JPanel(new GridLayout(3, 1, 6, 6));
        rightPanel.setPreferredSize(new java.awt.Dimension(270, 0));

        JPanel manualPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        manualPanel.setBorder(BorderFactory.createTitledBorder("Durasi Manual Lampu Aktif (UC-03)"));
        manualPanel.add(new JLabel("Durasi (dtk):"));
        manualPanel.add(txtManualDuration);
        manualPanel.add(btnApplyManual);

        JPanel emergencyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        emergencyPanel.setBorder(BorderFactory.createTitledBorder("Kendaraan Darurat (UC-06)"));
        emergencyPanel.add(new JLabel("Arah:"));
        emergencyPanel.add(cmbEmergencyDirection);
        emergencyPanel.add(btnSendEmergency);

        JPanel statsPanel = new JPanel(new GridLayout(5, 1, 2, 2));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Statistik Real-Time (UC-04)"));
        statsPanel.add(lblPassed);
        statsPanel.add(lblAvgQueue);
        statsPanel.add(lblAvgWait);
        statsPanel.add(lblPreemption);
        statsPanel.add(lblTotalOverflow);

        rightPanel.add(manualPanel);
        rightPanel.add(emergencyPanel);
        rightPanel.add(statsPanel);
        root.add(rightPanel, BorderLayout.EAST);

        // Bagian bawah: Log Aktivitas
        JScrollPane logScroll = new JScrollPane(txtLog);
        logScroll.setBorder(BorderFactory.createTitledBorder("Log Aktivitas Simulasi"));
        root.add(logScroll, BorderLayout.SOUTH);

        return root;
    }

    private JPanel buildHistoryTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnRefresh = new JButton("Muat Ulang Riwayat");
        JButton btnDetail = new JButton("Lihat Detail Laporan");

        btnRefresh.addActionListener(e -> loadHistoryTable());
        btnDetail.addActionListener(e -> showSelectedHistoryDetail());

        toolbar.add(btnRefresh);
        toolbar.add(btnDetail);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(historyTable), BorderLayout.CENTER);
        return panel;
    }

    private void bindActions() {
        btnSaveConfig.addActionListener(e -> {
            try {
                int baseSec = Integer.parseInt(txtBaseGreen.getText().trim());
                int minSec = Integer.parseInt(txtMinGreen.getText().trim());
                int maxSec = Integer.parseInt(txtMaxGreen.getText().trim());
                operator.setConfig(simulation, baseSec, minSec, maxSec);
                refreshUI();
                JOptionPane.showMessageDialog(this, "Konfigurasi berhasil disimpan.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Masukkan angka bulat yang valid untuk durasi.", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Konfigurasi Tidak Valid", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnStart.addActionListener(e -> {
            operator.startSim(simulation);
            simulationTimer.start();
            refreshUI();
        });

        btnPause.addActionListener(e -> {
            simulationTimer.stop();
            operator.pauseSim(simulation);
            refreshUI();
        });

        btnStop.addActionListener(e -> {
            simulationTimer.stop();
            SimulationReport report = operator.stopSim(simulation);
            operator.viewReport(report);
            refreshUI();
            loadHistoryTable();

            String msg = report.toSummaryText();
            if (simulation.getLastErrorMessage() != null) {
                msg += "\n\nCatatan: " + simulation.getLastErrorMessage();
            }
            JOptionPane.showMessageDialog(this, msg, "Laporan Simulasi (UC-07)", JOptionPane.INFORMATION_MESSAGE);
        });

        btnApplyManual.addActionListener(e -> {
            try {
                int sec = Integer.parseInt(txtManualDuration.getText().trim());
                operator.setManualDuration(simulation.getController(), sec);
                refreshUI();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Masukkan angka bulat yang valid.", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnSendEmergency.addActionListener(e -> {
            if (!Simulation.STATUS_RUNNING.equals(simulation.getStatus())) {
                JOptionPane.showMessageDialog(this, "Mulai simulasi terlebih dahulu sebelum mengirim kendaraan darurat.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            String direction = (String) cmbEmergencyDirection.getSelectedItem();
            simulation.dispatchEmergencyVehicle(direction);
            refreshUI();
        });
    }

    private void refreshUI() {
        String status = simulation.getStatus();
        boolean isRunning = Simulation.STATUS_RUNNING.equals(status);
        boolean isPaused = Simulation.STATUS_PAUSED.equals(status);

        lblSimStatus.setText("Status: " + status);
        lblElapsed.setText("Waktu: " + simulation.getElapsedSec() + " dtk");

        btnStart.setEnabled(!isRunning);
        btnPause.setEnabled(isRunning);
        btnStop.setEnabled(isRunning || isPaused);
        btnApplyManual.setEnabled(isRunning || isPaused);
        btnSendEmergency.setEnabled(isRunning);

        List<TrafficLight> lights = simulation.getIntersection().getLights();
        List<Lane> lanes = simulation.getIntersection().getLanes();
        for (int i = 0; i < lanePanels.size(); i++) {
            lanePanels.get(i).updateState(lights.get(i), lanes.get(i));
        }

        lblPassed.setText("Kendaraan Lewat: " + simulation.getPassedVehicles());
        lblAvgQueue.setText(String.format("Rata-rata Antrean: %.2f", simulation.getAverageQueueLength()));
        lblAvgWait.setText(String.format("Rata-rata Tunggu: %.2f dtk", simulation.getAverageWaitTimeSec()));
        lblPreemption.setText("Preemption: " + simulation.getController().getPreemptionCount());
        lblTotalOverflow.setText("Total Overflow: " + simulation.getIntersection().getTotalOverflow());

        StringBuilder sb = new StringBuilder();
        for (String line : simulation.getEventLogs()) {
            sb.append(line).append('\n');
        }
        txtLog.setText(sb.toString());
        txtLog.setCaretPosition(txtLog.getDocument().getLength());
    }

    private void loadHistoryTable() {
        historyTableModel.setRowCount(0);
        try {
            loadedHistory = historyRepository.loadAll();
            for (SimulationReport r : loadedHistory) {
                historyTableModel.addRow(new Object[]{
                        r.getSessionId(),
                        r.getStartTime(),
                        r.getTotalDurationSec(),
                        String.format("%.2f", r.getAvgQueueLength()),
                        String.format("%.2f", r.getAvgWaitTimeSec()),
                        r.getPassedVehicles(),
                        r.getPreemptionCount(),
                        r.getTotalOverflow()
                });
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat riwayat simulasi: " + ex.getMessage(),
                    "Error IO", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showSelectedHistoryDetail() {
        int selectedRow = historyTable.getSelectedRow();
        if (selectedRow < 0 || selectedRow >= loadedHistory.size()) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu baris riwayat terlebih dahulu.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        SimulationReport report = loadedHistory.get(selectedRow);
        operator.viewReport(report);
        JOptionPane.showMessageDialog(this, report.toSummaryText(), "Detail Laporan Simulasi", JOptionPane.INFORMATION_MESSAGE);
    }
}
