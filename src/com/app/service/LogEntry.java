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

/** Một dòng nhật ký: thời gian, tên file, thao tác, thuật toán, kích thước, trạng thái. */
public final class LogEntry {
    public static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public final String time;
    public final String fileName;
    public final String operation;
    public final String algorithm;
    public final long sizeBytes;
    public final String status;

    public LogEntry(String time, String fileName, String operation, String algorithm, long sizeBytes, String status) {
        this.time = time;
        this.fileName = fileName;
        this.operation = operation;
        this.algorithm = algorithm;
        this.sizeBytes = sizeBytes;
        this.status = status;
    }

    public static LogEntry now(String fileName, OperationType type, String algorithm, long sizeBytes, Status status) {
        return new LogEntry(LocalDateTime.now().format(TIME_FORMAT), fileName, type.name(),
                algorithm, sizeBytes, status.name());
    }

    public String toCsv() {
        return csv(time) + "," + csv(fileName) + "," + csv(operation) + "," + csv(algorithm) + ","
                + sizeBytes + "," + csv(status);
    }

    public static LogEntry fromFields(List<String> f) {
        if (f.size() < 6) return null;
        long size;
        try {
            size = Long.parseLong(f.get(4).trim());
        } catch (NumberFormatException e) {
            size = 0;
        }
        return new LogEntry(f.get(0), f.get(1), f.get(2), f.get(3), size, f.get(5));
    }

    private static String csv(String s) {
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    /** Tách một dòng CSV có hỗ trợ dấu nháy kép. */
    public static List<String> parseCsvLine(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') { sb.append('"'); i++; }
                    else inQuotes = false;
                } else sb.append(c);
            } else if (c == '"') inQuotes = true;
            else if (c == ',') { out.add(sb.toString()); sb.setLength(0); }
            else sb.append(c);
        }
        out.add(sb.toString());
        return out;
    }

    public static String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        double v = bytes;
        String[] units = {"KB", "MB", "GB", "TB"};
        int i = -1;
        while (v >= 1024 && i < units.length - 1) { v /= 1024; i++; }
        return String.format("%.2f %s", v, units[i]);
    }
}
