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

/** Lớp Service trung gian nối giao diện Swing với tầng Crypto & I/O. */
public final class CryptoService {
    private final HistoryLogger logger;

    public CryptoService() {
        this(Paths.get(System.getProperty("user.home"), "FileEncryptionTool").resolve("history_log.csv"));
    }

    /** Cho phép chỉ định file log riêng (dùng trong kiểm thử). */
    public CryptoService(Path logFile) {
        this.logger = new HistoryLogger(logFile);
    }

    public CryptoWorker createTask(OperationType type, String algorithm, File in, File out,
                            char[] password, TaskListener listener) {
        return new CryptoWorker(type, algorithm, in, out, password, logger, listener);
    }

    public List<LogEntry> getHistory() { return logger.readAll(); }
    public void clearHistory() { logger.clear(); }
    public Path getLogPath() { return logger.getFile(); }
}
