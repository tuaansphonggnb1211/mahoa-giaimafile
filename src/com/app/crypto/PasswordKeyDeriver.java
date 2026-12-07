package com.app.crypto;

import javax.crypto.*;
import javax.crypto.spec.*;
import java.security.*;

// Thành viên 1 - feature/crypto-core | package com.app.crypto

/** Sinh khóa từ mật khẩu bằng PBKDF2WithHmacSHA256; sinh Salt/IV ngẫu nhiên bằng SecureRandom. */
public final class PasswordKeyDeriver {
    public static final int ITERATIONS = 65_536;
    public static final int SALT_LENGTH = 16;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordKeyDeriver() { }

    public static byte[] randomBytes(int length) {
        byte[] bytes = new byte[length];
        RANDOM.nextBytes(bytes);
        return bytes;
    }

    public static SecretKey deriveKey(char[] password, byte[] salt, Encryptor encryptor) throws CryptoException {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, encryptor.getKeyLengthBits());
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] keyBytes = factory.generateSecret(spec).getEncoded();
            return new SecretKeySpec(keyBytes, encryptor.getName());
        } catch (GeneralSecurityException e) {
            throw new CryptoException("Không thể sinh khóa từ mật khẩu: " + e.getMessage(), e);
        } finally {
            spec.clearPassword();
        }
    }
}
