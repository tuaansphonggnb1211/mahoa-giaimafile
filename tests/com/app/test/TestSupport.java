package com.app.test;

import com.app.io.TaskControl;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Tiện ích kiểm thử tối giản (không cần JUnit để giữ nguyên yêu cầu "không dùng thư viện ngoài"). */
public final class TestSupport {
    public interface Action { void run() throws Exception; }

    private static int passed;
    private static int failed;

    public static final TaskControl NO_CONTROL = new TaskControl() {
        @Override public boolean shouldStop() { return false; }
        @Override public void onProgress(long done, long total) { }
    };

    private TestSupport() { }

    public static void section(String title) { System.out.println("\n=== " + title + " ==="); }

    public static void check(String name, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "[PASS] " : "[FAIL] ") + name);
    }

    public static void expect(String name, Class<? extends Throwable> type, Action action) {
        try {
            action.run();
            check(name + " (không ném ngoại lệ)", false);
        } catch (Throwable t) {
            check(name + " [" + t.getClass().getSimpleName() + "]", type.isInstance(t));
        }
    }

    public static Path tempDir() throws IOException { return Files.createTempDirectory("fenc-test"); }

    public static File write(Path dir, String name, byte[] data) throws IOException {
        File f = new File(dir.toFile(), name);
        Files.write(f.toPath(), data);
        return f;
    }

    public static byte[] randomBytes(int n, long seed) {
        byte[] b = new byte[n];
        new java.util.Random(seed).nextBytes(b);
        return b;
    }

    public static int failed() { return failed; }
    public static int passed() { return passed; }
}
