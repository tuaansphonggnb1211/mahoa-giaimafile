package com.nhom.encryptor.history;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class HistoryLogger {

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String SEP = " | ";

    private final Path logFile;

    public HistoryLogger(Path logFile) {
        this.logFile = logFile;
    }

    public HistoryLogger() {
        this(Paths.get("history.log"));
    }

    public synchronized void log(String action, String fileName,
                                 boolean success, String message) throws IOException {
        String line = LocalDateTime.now().format(FMT)
                + SEP + clean(action)
                + SEP + clean(fileName)
                + SEP + (success ? "OK" : "FAIL")
                + SEP + clean(message)
                + System.lineSeparator();

        Path parent = logFile.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(logFile, line, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    public synchronized List<HistoryEntry> readAll() throws IOException {
        List<HistoryEntry> result = new ArrayList<>();
        if (!Files.exists(logFile)) {
            return result;
        }
        for (String line : Files.readAllLines(logFile, StandardCharsets.UTF_8)) {
            if (line.isBlank()) continue;
            String[] p = line.split("\\s\\|\\s", 5);
            if (p.length < 4) continue;
            result.add(new HistoryEntry(
                    p[0], p[1], p[2], "OK".equals(p[3]),
                    p.length == 5 ? p[4] : ""));
        }
        return result;
    }

    public synchronized void clear() throws IOException {
        Files.deleteIfExists(logFile);
    }

    private static String clean(String s) {
        if (s == null) return "";
        return s.replace("|", "/").replace("\r", " ").replace("\n", " ").trim();
    }
}