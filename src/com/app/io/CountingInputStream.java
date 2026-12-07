package com.app.io;

import com.app.crypto.*;
import javax.crypto.*;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.Arrays;

// Thành viên 2 - feature/file-io | package com.app.io

/** Luồng lọc đếm số byte đã đọc từ file thật (dùng để tính % tiến độ giải mã). */
public final class CountingInputStream extends FilterInputStream {
    private long count;

    public CountingInputStream(InputStream in) { super(in); }

    @Override public int read() throws IOException {
        int b = super.read();
        if (b >= 0) count++;
        return b;
    }

    @Override public int read(byte[] b, int off, int len) throws IOException {
        int n = super.read(b, off, len);
        if (n > 0) count += n;
        return n;
    }

    @Override public long skip(long n) throws IOException {
        long skipped = super.skip(n);
        if (skipped > 0) count += skipped;
        return skipped;
    }

    public long getCount() { return count; }
}
