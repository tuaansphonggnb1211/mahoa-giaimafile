package com.app.io;

import com.app.crypto.*;
import javax.crypto.*;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.Arrays;

// Thành viên 2 - feature/file-io | package com.app.io

/** Mã hóa / giải mã file dạng luồng theo buffer 8KB, không nạp cả file vào RAM. */
public final class FileCryptoProcessor {
    public static final int BUFFER_SIZE = 8 * 1024;

    private FileCryptoProcessor() { }

    /**
     * Mã hóa: (1) tính SHA-256 file gốc, (2) ghi Header, (3) ghi dữ liệu qua CipherOutputStream.
     * Tiến độ: nửa đầu = băm, nửa sau = mã hóa.
     */
    public static void encrypt(File in, File out, char[] password, Encryptor encryptor, TaskControl control)
            throws IOException, CryptoException, OperationCancelledException {
        ensureDifferent(in, out);
        long size = Math.max(1, in.length());
        long total = size * 2;

        byte[] hash = ChecksumUtil.sha256(in, control, 0, total);      // mở file nguồn -> FileNotFoundException nếu mất

        byte[] salt = PasswordKeyDeriver.randomBytes(PasswordKeyDeriver.SALT_LENGTH);
        byte[] iv = PasswordKeyDeriver.randomBytes(encryptor.getIvLength());
        SecretKey key = PasswordKeyDeriver.deriveKey(password, salt, encryptor);
        Cipher cipher = encryptor.initCipher(Cipher.ENCRYPT_MODE, key, iv);
        EncHeader header = new EncHeader(encryptor.getName(), salt, iv, hash);

        boolean success = false;
        try {
            try (DataOutputStream dos = new DataOutputStream(
                    new BufferedOutputStream(new FileOutputStream(out), BUFFER_SIZE))) {
                header.write(dos);
                dos.flush();
                try (InputStream is = new BufferedInputStream(new FileInputStream(in), BUFFER_SIZE);
                     CipherOutputStream cos = new CipherOutputStream(dos, cipher)) {
                    byte[] buffer = new byte[BUFFER_SIZE];
                    long done = 0;
                    int n;
                    while ((n = is.read(buffer)) != -1) {
                        if (control.shouldStop()) throw new OperationCancelledException();
                        cos.write(buffer, 0, n);
                        done += n;
                        control.onProgress(size + done, total);
                    }
                }
            }
            success = true;
        } finally {
            if (!success) Files.deleteIfExists(out.toPath());          // xóa file .enc ghi dở
        }
    }

    /**
     * Giải mã: đọc Header (kiểm tra Magic + thuật toán) -> sinh khóa -> giải mã qua CipherInputStream
     * -> đối chiếu SHA-256. Mọi lỗi/hủy đều xóa file xuất dở.
     */
    public static void decrypt(File in, File out, char[] password, Encryptor selected, TaskControl control)
            throws IOException, CryptoException, InvalidFileFormatException, OperationCancelledException {
        ensureDifferent(in, out);
        long total = Math.max(1, in.length());

        try (CountingInputStream counter = new CountingInputStream(new FileInputStream(in));
             DataInputStream dis = new DataInputStream(new BufferedInputStream(counter, BUFFER_SIZE))) {

            EncHeader header = EncHeader.read(dis);                    // sai Magic -> InvalidFileFormatException

            if (!header.algorithm.equalsIgnoreCase(selected.getName())) {
                throw new InvalidFileFormatException("Thuật toán đã chọn (" + selected.getName()
                        + ") không khớp với thuật toán của file đã mã hóa (" + header.algorithm + ").");
            }
            if (header.iv.length != selected.getIvLength()) {
                throw new InvalidFileFormatException("Header file .enc bị hỏng (độ dài IV không khớp thuật toán).");
            }

            SecretKey key = PasswordKeyDeriver.deriveKey(password, header.salt, selected);
            Cipher cipher = selected.initCipher(Cipher.DECRYPT_MODE, key, header.iv);
            MessageDigest md = ChecksumUtil.newSha256();

            boolean success = false;
            try {
                try (CipherInputStream cis = new CipherInputStream(dis, cipher);
                     OutputStream os = new BufferedOutputStream(new FileOutputStream(out), BUFFER_SIZE)) {
                    byte[] buffer = new byte[BUFFER_SIZE];
                    int n;
                    while ((n = cis.read(buffer)) != -1) {
                        if (control.shouldStop()) throw new OperationCancelledException();
                        md.update(buffer, 0, n);
                        os.write(buffer, 0, n);
                        control.onProgress(counter.getCount(), total);
                    }
                }
                if (!ChecksumUtil.matches(md.digest(), header.sha256)) {
                    throw new CryptoException("Mã băm SHA-256 không khớp: dữ liệu đã bị hỏng/chỉnh sửa hoặc mật khẩu không chính xác.");
                }
                success = true;
            } catch (IOException e) {
                CryptoException translated = translate(e);
                if (translated != null) throw translated;
                throw e;
            } finally {
                if (!success) Files.deleteIfExists(out.toPath());      // không để lại file giải mã hỏng
            }
        }
    }

    /** CipherInputStream bọc BadPaddingException/IllegalBlockSizeException trong IOException -> bóc ra. */
    private static CryptoException translate(IOException e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof BadPaddingException) {
                return new CryptoException("Mật khẩu không chính xác!", e);
            }
            if (t instanceof IllegalBlockSizeException) {
                return new CryptoException("Dữ liệu mã hóa bị hỏng hoặc bị cắt (kích thước khối không hợp lệ).", e);
            }
        }
        return null;
    }

    private static void ensureDifferent(File in, File out) throws IOException {
        if (in.getCanonicalFile().equals(out.getCanonicalFile())) {
            throw new IOException("File nguồn và file đích không được trùng nhau.");
        }
    }
}
