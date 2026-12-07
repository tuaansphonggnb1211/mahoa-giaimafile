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

/** Tác vụ nền: chạy mã hóa/giải mã trên luồng riêng, cập nhật % và hỗ trợ hủy. */
public final class CryptoWorker extends SwingWorker<Void, Void> implements TaskControl {
    private final OperationType type;
    private final String algorithm;
    private final File inputFile;
    private final File outputFile;
    private final char[] password;
    private final HistoryLogger logger;
    private final TaskListener listener;
    private final long sizeForLog;

    public CryptoWorker(OperationType type, String algorithm, File inputFile, File outputFile,
                 char[] password, HistoryLogger logger, TaskListener listener) {
        this.type = type;
        this.algorithm = algorithm;
        this.inputFile = inputFile;
        this.outputFile = outputFile;
        this.password = password;
        this.logger = logger;
        this.listener = listener;
        this.sizeForLog = inputFile.length();
    }

    @Override
    protected Void doInBackground() throws Exception {
        try {
            Encryptor encryptor = EncryptorFactory.create(algorithm);
            if (type == OperationType.ENCRYPT) {
                FileCryptoProcessor.encrypt(inputFile, outputFile, password, encryptor, this);
            } else {
                FileCryptoProcessor.decrypt(inputFile, outputFile, password, encryptor, this);
            }
            if (isCancelled()) {                                        // hủy sát lúc vừa xong -> dọn file
                Files.deleteIfExists(outputFile.toPath());
            } else {
                setProgress(100);
            }
        } finally {
            Arrays.fill(password, '\0');
        }
        return null;
    }

    @Override
    public boolean shouldStop() {
        return isCancelled() || Thread.currentThread().isInterrupted();
    }

    @Override
    public void onProgress(long done, long total) {
        int percent = total <= 0 ? 100 : (int) Math.min(100L, done * 100L / total);
        setProgress(Math.max(0, percent));
    }

    @Override
    protected void done() {
        Status status;
        String message;
        if (isCancelled()) {
            status = Status.CANCELLED;
            message = "Đã hủy tác vụ";
        } else {
            try {
                get();
                status = Status.SUCCESS;
                message = type.label + " thành công!\nFile xuất: " + outputFile.getAbsolutePath();
            } catch (CancellationException e) {
                status = Status.CANCELLED;
                message = "Đã hủy tác vụ";
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                status = Status.CANCELLED;
                message = "Đã hủy tác vụ";
            } catch (ExecutionException e) {
                Throwable cause = e.getCause();
                if (cause instanceof OperationCancelledException) {
                    status = Status.CANCELLED;
                    message = "Đã hủy tác vụ";
                } else {
                    status = Status.FAILED;
                    message = describe(cause);
                }
            }
        }
        logger.append(LogEntry.now(inputFile.getName(), type, algorithm, sizeForLog, status));
        switch (status) {
            case SUCCESS:   listener.onSuccess(message); break;
            case CANCELLED: listener.onCancelled(message); break;
            default:        listener.onFailure(message); break;
        }
    }

    /** Chuyển ngoại lệ kỹ thuật thành thông báo dễ hiểu cho người dùng. */
    private String describe(Throwable t) {
        if (t instanceof CryptoException || t instanceof InvalidFileFormatException) {
            return t.getMessage();
        }
        if (t instanceof FileNotFoundException || t instanceof IOException) {
            if (!inputFile.exists()) {
                return "Không tìm thấy file nguồn (có thể đã bị xóa hoặc di chuyển):\n" + inputFile.getAbsolutePath();
            }
            if (!inputFile.canRead()) {
                return "Không đọc được file nguồn:\n" + inputFile.getAbsolutePath();
            }
            return "Lỗi đọc/ghi file: " + t.getMessage();
        }
        return "Lỗi không xác định: " + (t == null ? "null" : t.toString());
    }
}
