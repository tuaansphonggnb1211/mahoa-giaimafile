package com.app.io;

import com.app.crypto.*;
import javax.crypto.*;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.Arrays;

// Thành viên 2 - feature/file-io | package com.app.io

/** Cầu nối giữa tầng I/O và tầng điều phối: báo tiến độ & kiểm tra yêu cầu hủy. */
public interface TaskControl {
    /** true nếu tác vụ cần dừng ngay (SwingWorker bị cancel hoặc luồng bị interrupt). */
    boolean shouldStop();

    /** Báo tiến độ: đã xử lý "done" trên tổng "total" (đơn vị byte). */
    void onProgress(long done, long total);
}
