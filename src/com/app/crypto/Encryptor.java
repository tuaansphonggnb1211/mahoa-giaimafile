package com.app.crypto;

import javax.crypto.*;
import javax.crypto.spec.*;
import java.security.*;

// Thành viên 1 - feature/crypto-core | package com.app.crypto

/** Strategy Interface: mỗi thuật toán mã hóa là một chiến lược cài đặt giao diện này. */
public interface Encryptor {
    /** Tên ngắn của thuật toán, ví dụ "AES". */
    String getName();

    /** Chuỗi transformation, ví dụ "AES/CBC/PKCS5Padding". */
    String getTransformation();

    /** Độ dài khóa (bit) sinh ra từ PBKDF2. */
    int getKeyLengthBits();

    /** Độ dài vector khởi tạo IV (byte) = kích thước khối của thuật toán. */
    int getIvLength();

    /** Khởi tạo Cipher ở chế độ ENCRYPT_MODE / DECRYPT_MODE. */
    Cipher initCipher(int opMode, SecretKey key, byte[] iv) throws CryptoException;
}
