package com.app.crypto;

import javax.crypto.*;
import javax.crypto.spec.*;
import java.security.*;

public interface Encryptor {
    /** Tên ngắn của thuật toán */
    String getName();

    /** Chuỗi transformation */
    String getTransformation();

    /** Độ dài khóa sinh ra từ PBKDF2 */
    int getKeyLengthBits();

    /** Độ dài vector khởi tạo IV (byte) = kích thước khối của thuật toán */
    int getIvLength();

    /** Khởi tạo Cipher ở chế độ ENCRYPT_MODE / DECRYPT_MODE */
    Cipher initCipher(int opMode, SecretKey key, byte[] iv) throws CryptoException;
}
