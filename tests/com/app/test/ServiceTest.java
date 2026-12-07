package com.app.test;

import com.app.service.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static com.app.test.TestSupport.*;

/** Unit Test tầng Service: SwingWorker, hủy luồng, nhật ký CSV (Thành viên 3 - com.app.service). */
public final class ServiceTest {
    private ServiceTest() { }

    private static final class Result {
        volatile String kind = "TIMEOUT";
        volatile String message = "";
    }

    /** Chạy một tác vụ nền và chờ kết quả. cancelAtPercent < 0: không hủy. */
    private static Result runTask(CryptoService s, OperationType t, File in, File out, String pw, String alg,
                                  int cancelAtPercent) throws Exception {
        Result res = new Result();
        CountDownLatch latch = new CountDownLatch(1);
        TaskListener tl = new TaskListener() {
            @Override public void onSuccess(String m) { res.kind = "SUCCESS"; res.message = m; latch.countDown(); }
            @Override public void onFailure(String m) { res.kind = "FAILED"; res.message = m; latch.countDown(); }
            @Override public void onCancelled(String m) { res.kind = "CANCELLED"; res.message = m; latch.countDown(); }
        };
        CryptoWorker w = s.createTask(t, alg, in, out, pw.toCharArray(), tl);
        if (cancelAtPercent >= 0) {
            w.addPropertyChangeListener(evt -> {
                if ("progress".equals(evt.getPropertyName()) && (Integer) evt.getNewValue() >= cancelAtPercent) {
                    w.cancel(true);
                }
            });
        }
        w.execute();
        latch.await(120, TimeUnit.SECONDS);
        Thread.sleep(300);                                              // chờ luồng nền dọn file
        return res;
    }

    public static void run() throws Exception {
        section("TV3 - com.app.service");
        Path dir = tempDir();

        // --- LogEntry / HistoryLogger ---
        List<String> f = LogEntry.parseCsvLine("\"a,\"\"b\"\".pdf\",x,\"\"");
        check("CSV: tách đúng trường có dấu phẩy và nháy kép", f.size() == 3 && f.get(0).equals("a,\"b\".pdf") && f.get(2).isEmpty());
        check("formatSize: B / KB / MB",
                LogEntry.formatSize(512).equals("512 B") && LogEntry.formatSize(2048).contains("KB")
                        && LogEntry.formatSize(5L * 1024 * 1024).contains("MB"));

        HistoryLogger logger = new HistoryLogger(new File(dir.toFile(), "log.csv").toPath());
        check("Log: chưa có file -> danh sách rỗng", logger.readAll().isEmpty());
        logger.append(LogEntry.now("a,\"b\".pdf", OperationType.ENCRYPT, "AES", 1234, Status.SUCCESS));
        logger.append(LogEntry.now("c.txt", OperationType.DECRYPT, "DES", 99, Status.FAILED));
        List<LogEntry> rows = logger.readAll();
        check("Log: ghi 2 dòng, đọc lại đủ và đúng nội dung",
                rows.size() == 2 && rows.get(0).fileName.equals("a,\"b\".pdf") && rows.get(0).sizeBytes == 1234
                        && rows.get(1).status.equals("FAILED") && rows.get(1).operation.equals("DECRYPT"));
        logger.clear();
        check("Log: xóa lịch sử", logger.readAll().isEmpty());

        // --- SwingWorker ---
        CryptoService svc = new CryptoService(new File(dir.toFile(), "history.csv").toPath());
        byte[] data = randomBytes(2_000_000, 5);
        File in = write(dir, "doc.bin", data);
        File enc = new File(dir.toFile(), "doc.bin.enc");
        File dec = new File(dir.toFile(), "doc.bin.dec");

        check("Worker: mã hóa SUCCESS", runTask(svc, OperationType.ENCRYPT, in, enc, "pw", "AES", -1).kind.equals("SUCCESS"));
        Result bad = runTask(svc, OperationType.DECRYPT, enc, dec, "sai", "AES", -1);
        check("Worker: sai mật khẩu -> FAILED \"Mật khẩu không chính xác!\"",
                bad.kind.equals("FAILED") && bad.message.contains("Mật khẩu không chính xác") && !dec.exists());
        check("Worker: giải mã SUCCESS và file khôi phục đúng",
                runTask(svc, OperationType.DECRYPT, enc, dec, "pw", "AES", -1).kind.equals("SUCCESS")
                        && Arrays.equals(data, Files.readAllBytes(dec.toPath())));
        Result wrongAlg = runTask(svc, OperationType.DECRYPT, enc, new File(dir.toFile(), "alg.out"), "pw", "DES", -1);
        check("Worker: sai thuật toán -> FAILED", wrongAlg.kind.equals("FAILED") && wrongAlg.message.contains("không khớp"));
        Result missing = runTask(svc, OperationType.ENCRYPT, new File(dir.toFile(), "nope"), new File(dir.toFile(), "n.enc"), "pw", "AES", -1);
        check("Worker: file nguồn mất -> FAILED \"Không tìm thấy file nguồn\"",
                missing.kind.equals("FAILED") && missing.message.contains("Không tìm thấy file nguồn"));

        File big = write(dir, "big.bin", randomBytes(32 * 1024 * 1024, 9));
        File bigEnc = new File(dir.toFile(), "big.enc");
        Result cancelled = runTask(svc, OperationType.ENCRYPT, big, bigEnc, "pw", "AES", 60);
        check("Worker: cancel(true) giữa chừng -> CANCELLED", cancelled.kind.equals("CANCELLED"));
        check("Worker: hủy xong file .enc dở bị xóa", !bigEnc.exists());

        List<LogEntry> hist = svc.getHistory();
        long ok = hist.stream().filter(e -> e.status.equals("SUCCESS")).count();
        long failed = hist.stream().filter(e -> e.status.equals("FAILED")).count();
        long canc = hist.stream().filter(e -> e.status.equals("CANCELLED")).count();
        check("Log: ghi đủ SUCCESS=2, FAILED=3, CANCELLED=1 (thực tế " + ok + "/" + failed + "/" + canc + ")",
                ok == 2 && failed == 3 && canc == 1);
    }
}
