package Utilities;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AuditLogWriter {

    private static final String LOG_DIR = "doc/logs";
    private static final String FILE_NAME = "auditlog.log";
    private static final DateTimeFormatter LINE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String logFilePath;

    public AuditLogWriter() {
        this.logFilePath = initializeLogFile();
    }

    private String initializeLogFile() {
        File dir = new File(LOG_DIR);
        if (!dir.exists() && !dir.mkdirs()) {
            System.err.println("Failed to create log directory: " + LOG_DIR);
        }

        String path = LOG_DIR + File.separator + FILE_NAME;

        try {
            File file = new File(path);
            if (file.createNewFile()) {
                System.out.println("Audit log created: " + file.getAbsolutePath());
            }
        } catch (IOException e) {
            System.err.println("Error creating audit log file: " + e.getMessage());
        }

        return path;
    }

    public synchronized void write(String line) {
        try (PrintWriter out = new PrintWriter(new FileWriter(logFilePath, true))) {
            String timestamp = LocalDateTime.now().format(LINE_FORMAT);
            out.println(timestamp + " | " + line);
        } catch (IOException e) {
            System.err.println("Error writing to audit log: " + e.getMessage());
        }
    }

    public String getLogFilePath() {
        return logFilePath;
    }
}
