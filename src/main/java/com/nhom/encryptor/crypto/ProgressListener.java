package com.nhom.encryptor.crypto;

public interface ProgressListener {
    void onProgress(long done, long total);
}