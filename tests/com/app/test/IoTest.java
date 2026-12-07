package com.app.test;

import com.app.crypto.*;
import com.app.io.*;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static com.app.test.TestSupport.*;

/** Unit Test tầng I/O & toàn vẹn dữ liệu (Thành viên 2 - com.app.io). */
public final class IoTest {
    private IoTest() { }

    private static String hex(byte[] b) {
        StringBuilder sb = new StringBuilder();
        for (byte x : b) sb.append(String.format("%02x", x));
        return sb.toString();
    }

    public static void run() throws Exception {
        section("TV2 - com.app.io");
        Path dir = tempDir();
        char[] pw = "MatKhau@123".toCharArray();
        Encryptor aes = EncryptorFactory.create("AES");
        Encryptor des = EncryptorFactory.create("DES");

        // --- Header ---
        EncHeader h = new EncHeader("AES", new byte[16], new byte[16], new byte[32]);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        h.write(new DataOutputStream(bos));
        EncHeader r = EncHeader.read(new DataInputStream(new ByteArrayInputStream(bos.toByteArray())));
        check("Header: ghi rồi đọc lại giữ nguyên thuật toán/Salt/IV/SHA-256",
                r.algorithm.equals("AES") && r.salt.length == 16 && r.iv.length == 16 && r.sha256.length == 32);
        expect("Header: sai Magic Bytes -> InvalidFileFormatException", InvalidFileFormatException.class,
                () -> EncHeader.read(new DataInputStream(new ByteArrayInputStream(new byte[]{'J', 'P', 'E', 'G', 1, 2, 3}))));
        expect("Header: file quá ngắn -> InvalidFileFormatException", InvalidFileFormatException.class,
                () -> EncHeader.read(new DataInputStream(new ByteArrayInputStream(new byte[]{'F', 'E', 'N', 'C'}))));

        // --- SHA-256 ---
        File abc = write(dir, "abc.txt", "abc".getBytes("UTF-8"));
        check("SHA-256 của \"abc\" đúng giá trị chuẩn",
                "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad".equals(hex(ChecksumUtil.sha256(abc, NO_CONTROL, 0, 3))));
        check("MessageDigest.isEqual: so khớp đúng/sai",
                ChecksumUtil.matches(new byte[]{1, 2}, new byte[]{1, 2}) && !ChecksumUtil.matches(new byte[]{1, 2}, new byte[]{1, 3}));

        // --- Round-trip, tiến độ ---
        byte[] data = randomBytes(300_007, 42);
        File plain = write(dir, "plain.bin", data);
        for (Encryptor e : new Encryptor[]{aes, des}) {
            File enc = new File(dir.toFile(), "p." + e.getName() + ".enc");
            File dec = new File(dir.toFile(), "p." + e.getName() + ".dec");
            final int[] max = {0};
            TaskControl ctl = new TaskControl() {
                @Override public boolean shouldStop() { return false; }
                @Override public void onProgress(long d, long t) { max[0] = (int) Math.max(max[0], d * 100 / t); }
            };
            FileCryptoProcessor.encrypt(plain, enc, pw, e, ctl);
            check(e.getName() + ": tiến độ mã hóa chạm 100%", max[0] == 100);
            FileCryptoProcessor.decrypt(enc, dec, pw, e, NO_CONTROL);
            check(e.getName() + ": giải mã khôi phục file gốc y hệt", Arrays.equals(data, Files.readAllBytes(dec.toPath())));
        }
        File empty = write(dir, "empty.bin", new byte[0]);
        File eEnc = new File(dir.toFile(), "empty.enc");
        File eDec = new File(dir.toFile(), "empty.dec");
        FileCryptoProcessor.encrypt(empty, eEnc, pw, aes, NO_CONTROL);
        FileCryptoProcessor.decrypt(eEnc, eDec, pw, aes, NO_CONTROL);
        check("Tầng io: file 0 byte vẫn round-trip (UI chặn trước)", eDec.length() == 0);

        File aesEnc = new File(dir.toFile(), "p.AES.enc");

        // --- Tình huống lỗi ---
        File o2 = new File(dir.toFile(), "wrong.out");
        expect("Sai mật khẩu -> CryptoException", CryptoException.class,
                () -> FileCryptoProcessor.decrypt(aesEnc, o2, "sai".toCharArray(), aes, NO_CONTROL));
        check("Sai mật khẩu: không để lại file xuất", !o2.exists());

        File o3 = new File(dir.toFile(), "fake.out");
        expect("File không phải .enc -> InvalidFileFormatException", InvalidFileFormatException.class,
                () -> FileCryptoProcessor.decrypt(plain, o3, pw, aes, NO_CONTROL));
        check("File lạ: không tạo file xuất", !o3.exists());

        byte[] raw = Files.readAllBytes(aesEnc.toPath());
        raw[raw.length / 2] ^= 0x5A;
        File tampered = write(dir, "tampered.enc", raw);
        File o3b = new File(dir.toFile(), "tampered.out");
        expect("File .enc bị sửa -> CryptoException", CryptoException.class,
                () -> FileCryptoProcessor.decrypt(tampered, o3b, pw, aes, NO_CONTROL));
        check("File bị sửa: không để lại file xuất", !o3b.exists());

        File o4 = new File(dir.toFile(), "alg.out");
        expect("Sai thuật toán -> InvalidFileFormatException", InvalidFileFormatException.class,
                () -> FileCryptoProcessor.decrypt(aesEnc, o4, pw, des, NO_CONTROL));
        check("Sai thuật toán: không tạo file xuất", !o4.exists());

        File o6 = new File(dir.toFile(), "missing.enc");
        expect("File nguồn mất -> FileNotFoundException", FileNotFoundException.class,
                () -> FileCryptoProcessor.encrypt(new File(dir.toFile(), "nope.txt"), o6, pw, aes, NO_CONTROL));
        check("File nguồn mất: không tạo file đích rỗng", !o6.exists());

        expect("Nguồn trùng đích -> IOException", IOException.class,
                () -> FileCryptoProcessor.encrypt(plain, plain, pw, aes, NO_CONTROL));

        File big = write(dir, "big.bin", randomBytes(8 * 1024 * 1024, 7));
        File o7 = new File(dir.toFile(), "big.enc");
        TaskControl cancelAt70 = new TaskControl() {
            private boolean stop;
            @Override public boolean shouldStop() { return stop; }
            @Override public void onProgress(long d, long t) { if (d * 100 / t >= 70) stop = true; }
        };
        expect("Hủy giữa chừng -> OperationCancelledException", OperationCancelledException.class,
                () -> FileCryptoProcessor.encrypt(big, o7, pw, aes, cancelAt70));
        check("Hủy: file .enc ghi dở đã bị xóa", !o7.exists());
    }
}
