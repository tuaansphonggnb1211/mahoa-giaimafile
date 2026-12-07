package com.app.io;

import com.app.crypto.*;
import javax.crypto.*;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

// Thành viên 2 - feature/file-io | package com.app.io

/** Tiện ích SHA-256 kiểm tra toàn vẹn dữ liệu. */
public final class ChecksumUtil {
    private ChecksumUtil() { }

    public static MessageDigest newSha256() throws CryptoException {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new CryptoException("Không hỗ trợ SHA-256 trên JVM này.", e);
        }
    }

    /** Tính SHA-256 của file theo từng khối 8KB; báo tiến độ với độ lệch offset trên tổng total. */
    public static byte[] sha256(File file, TaskControl control, long offset, long total)
            throws IOException, CryptoException, OperationCancelledException {
        MessageDigest md = newSha256();
        byte[] buffer = new byte[FileCryptoProcessor.BUFFER_SIZE];
        long done = 0;
        try (InputStream in = new BufferedInputStream(new FileInputStream(file), FileCryptoProcessor.BUFFER_SIZE)) {
            int n;
            while ((n = in.read(buffer)) != -1) {
                if (control.shouldStop()) throw new OperationCancelledException();
                md.update(buffer, 0, n);
                done += n;
                control.onProgress(offset + done, total);
            }
        }
        return md.digest();
    }

    public static boolean matches(byte[] a, byte[] b) {
        return MessageDigest.isEqual(a, b);
    }
}
