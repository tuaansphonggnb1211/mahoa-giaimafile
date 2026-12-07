package com.app.crypto;

import javax.crypto.*;
import javax.crypto.spec.*;
import java.security.*;

public final class EncryptorFactory {
    private EncryptorFactory() { }

    public static String[] names() { return new String[]{"AES", "DES"}; }

    public static Encryptor create(String name) throws CryptoException {
        if ("AES".equalsIgnoreCase(name)) return new AesEncryptor();
        if ("DES".equalsIgnoreCase(name)) return new DesEncryptor();
        throw new CryptoException("Thuật toán không được hỗ trợ: " + name);
    }
}
