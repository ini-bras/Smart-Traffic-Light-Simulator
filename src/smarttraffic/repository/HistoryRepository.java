package smarttraffic.repository;

import smarttraffic.core.SimulationReport;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Menyimpan dan memuat riwayat SimulationReport ke file CSV lokal (BR-10, FR-10, NFR-03).
 */
public class HistoryRepository {
    private static final String HEADER =
            "sessionId,startTime,totalDurationSec,avgQueueLength,avgWaitTimeSec,passedVehicles,preemptionCount,totalOverflow";

    private final String filePath;

    public HistoryRepository(String filePath) {
        this.filePath = filePath;
    }

    public String getFilePath() {
        return filePath;
    }

    public void save(SimulationReport report) throws IOException {
        if (report == null) {
            return;
        }
        File file = new File(filePath);
        boolean needsHeader = !file.exists() || file.length() == 0;

        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))) {
            if (needsHeader) {
                writer.write(HEADER);
                writer.newLine();
            }
            String line = String.format(
                    Locale.US,
                    "%s,%s,%d,%.2f,%.2f,%d,%d,%d",
                    sanitize(report.getSessionId()),
                    sanitize(report.getStartTime()),
                    report.getTotalDurationSec(),
                    report.getAvgQueueLength(),
                    report.getAvgWaitTimeSec(),
                    report.getPassedVehicles(),
                    report.getPreemptionCount(),
                    report.getTotalOverflow()
            );
            writer.write(line);
            writer.newLine();
        }
    }

    public List<SimulationReport> loadAll() throws IOException {
        List<SimulationReport> reports = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            return reports;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    if (line.startsWith("sessionId,")) {
                        continue;
                    }
                }
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length >= 7) {
                    try {
                        String sessionId = parts[0].trim();
                        String startTime = parts[1].trim();
                        int duration = Integer.parseInt(parts[2].trim());
                        double avgQueue = Double.parseDouble(parts[3].trim());
                        double avgWait = Double.parseDouble(parts[4].trim());
                        int passed = Integer.parseInt(parts[5].trim());
                        int preemption = Integer.parseInt(parts[6].trim());
                        int overflow = parts.length >= 8 ? Integer.parseInt(parts[7].trim()) : 0;

                        reports.add(new SimulationReport(
                                sessionId, startTime, duration,
                                avgQueue, avgWait, passed, preemption, overflow
                        ));
                    } catch (NumberFormatException ignored) {
                        // Lewati baris yang tidak valid agar aplikasi tetap andal
                    }
                }
            }
        }
        return reports;
    }

    private String sanitize(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(",", ";").replace("\n", " ").replace("\r", " ");
    }
}
