package com.app.io;

import com.app.crypto.*;
import javax.crypto.*;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.Arrays;

/** Báo tiến độ & kiểm tra yêu cầu hủy. */
public interface TaskControl {
    boolean shouldStop();
    void onProgress(long done, long total);
}
