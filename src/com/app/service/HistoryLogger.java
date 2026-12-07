package com.app.service;

import com.app.crypto.*;
import com.app.io.*;
import javax.swing.SwingWorker;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;

// Thành viên 3 - feature/service-worker | package com.app.service

/** Ghi/đọc lịch sử thao tác ra file CSV bằng BufferedWriter / BufferedReader. */
public final class HistoryLogger {
    private static final String CSV_HEADER = "Time,File,Operation,Algorithm,SizeBytes,Status";
    private final Path file;

    public HistoryLogger(Path file) { this.file = file; }

    public Path getFile() { return file; }

    public synchronized void append(LogEntry entry) {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) Files.createDirectories(parent);
            boolean isNew = !Files.exists(file) || Files.size(file) == 0;
            try (BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                if (isNew) { w.write(CSV_HEADER); w.newLine(); }
                w.write(entry.toCsv());
                w.newLine();
            }
        } catch (IOException e) {
            System.err.println("Không thể ghi nhật ký: " + e.getMessage());
        }
    }

    public synchronized List<LogEntry> readAll() {
        List<LogEntry> list = new ArrayList<>();
        if (!Files.exists(file)) return list;
        try (BufferedReader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line = r.readLine();                                 // bỏ dòng tiêu đề
            while ((line = r.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                LogEntry e = LogEntry.fromFields(LogEntry.parseCsvLine(line));
                if (e != null) list.add(e);
            }
        } catch (IOException e) {
            System.err.println("Không thể đọc nhật ký: " + e.getMessage());
        }
        return list;
    }

    public synchronized void clear() {
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            System.err.println("Không thể xóa nhật ký: " + e.getMessage());
        }
    }
}
