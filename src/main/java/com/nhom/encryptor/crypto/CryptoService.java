package com.nhom.encryptor.crypto;

import java.io.File;

public interface CryptoService {
    void encrypt(File in, File out, char[] password, ProgressListener listener) throws Exception;
    void decrypt(File in, File out, char[] password, ProgressListener listener) throws Exception;
}