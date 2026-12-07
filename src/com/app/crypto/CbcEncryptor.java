package com.app.crypto;

import javax.crypto.*;
import javax.crypto.spec.*;
import java.security.*;

// Thành viên 1 - feature/crypto-core | package com.app.crypto

/** Lớp trừu tượng dùng chung cho các thuật toán khối chạy mode CBC + PKCS5Padding. */
public abstract class CbcEncryptor implements Encryptor {
    private final String name;
    private final int keyLengthBits;
    private final int ivLength;

    protected CbcEncryptor(String name, int keyLengthBits, int ivLength) {
        this.name = name;
        this.keyLengthBits = keyLengthBits;
        this.ivLength = ivLength;
    }

    @Override public String getName() { return name; }
    @Override public String getTransformation() { return name + "/CBC/PKCS5Padding"; }
    @Override public int getKeyLengthBits() { return keyLengthBits; }
    @Override public int getIvLength() { return ivLength; }

    @Override
    public Cipher initCipher(int opMode, SecretKey key, byte[] iv) throws CryptoException {
        try {
            Cipher cipher = Cipher.getInstance(getTransformation());
            cipher.init(opMode, key, new IvParameterSpec(iv));
            return cipher;
        } catch (GeneralSecurityException e) {
            throw new CryptoException("Không thể khởi tạo thuật toán " + name + ": " + e.getMessage(), e);
        }
    }
}
