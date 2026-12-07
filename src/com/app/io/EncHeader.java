package com.app.io;

import com.app.crypto.*;
import javax.crypto.*;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.Arrays;

// Thành viên 2 - feature/file-io | package com.app.io

/** Header của file .enc: Magic Bytes, phiên bản, thuật toán, Salt, IV, SHA-256 file gốc. */
public final class EncHeader {
    public static final byte[] MAGIC = {'F', 'E', 'N', 'C'};
    public static final int VERSION = 1;
    public static final int SHA256_LENGTH = 32;

    public final String algorithm;
    public final byte[] salt;
    public final byte[] iv;
    public final byte[] sha256;

    public EncHeader(String algorithm, byte[] salt, byte[] iv, byte[] sha256) {
        this.algorithm = algorithm;
        this.salt = salt;
        this.iv = iv;
        this.sha256 = sha256;
    }

    public void write(DataOutputStream out) throws IOException {
        out.write(MAGIC);
        out.writeByte(VERSION);
        out.writeUTF(algorithm);
        out.writeByte(salt.length);
        out.write(salt);
        out.writeByte(iv.length);
        out.write(iv);
        out.writeByte(sha256.length);
        out.write(sha256);
    }

    public static EncHeader read(DataInputStream in) throws IOException, InvalidFileFormatException {
        try {
            byte[] magic = new byte[MAGIC.length];
            in.readFully(magic);
            if (!Arrays.equals(magic, MAGIC)) {
                throw new InvalidFileFormatException(
                        "File không đúng định dạng .enc của ứng dụng (sai Magic Bytes).");
            }
            int version = in.readUnsignedByte();
            if (version != VERSION) {
                throw new InvalidFileFormatException("Phiên bản file .enc không được hỗ trợ: " + version);
            }
            String algorithm = in.readUTF();
            if (algorithm.isEmpty() || algorithm.length() > 16) {
                throw new InvalidFileFormatException("Header file .enc bị hỏng (tên thuật toán không hợp lệ).");
            }
            int saltLen = in.readUnsignedByte();
            if (saltLen < 8 || saltLen > 64) {
                throw new InvalidFileFormatException("Header file .enc bị hỏng (Salt không hợp lệ).");
            }
            byte[] salt = new byte[saltLen];
            in.readFully(salt);
            int ivLen = in.readUnsignedByte();
            if (ivLen < 1 || ivLen > 32) {
                throw new InvalidFileFormatException("Header file .enc bị hỏng (IV không hợp lệ).");
            }
            byte[] iv = new byte[ivLen];
            in.readFully(iv);
            int hashLen = in.readUnsignedByte();
            if (hashLen != SHA256_LENGTH) {
                throw new InvalidFileFormatException("Header file .enc bị hỏng (mã băm SHA-256 không hợp lệ).");
            }
            byte[] sha256 = new byte[hashLen];
            in.readFully(sha256);
            return new EncHeader(algorithm, salt, iv, sha256);
        } catch (EOFException | UTFDataFormatException e) {
            throw new InvalidFileFormatException("File quá ngắn hoặc header bị hỏng, không phải file .enc hợp lệ.", e);
        }
    }
}
