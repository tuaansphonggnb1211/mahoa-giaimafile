package com.app.test;

import com.app.service.OperationType;
import com.app.ui.InputValidator;

import java.io.File;
import java.nio.file.Path;

import static com.app.test.TestSupport.*;

/** Kiểm thử logic kiểm tra đầu vào của giao diện (Thành viên 4 - com.app.ui). */
public final class UiTest {
    private UiTest() { }

    public static void run() throws Exception {
        section("TV4 - com.app.ui (InputValidator)");
        Path dir = tempDir();
        File ok = write(dir, "a.txt", new byte[]{1, 2, 3});
        File empty = write(dir, "empty.txt", new byte[0]);
        String in = ok.getAbsolutePath();
        String out = in + ".enc";
        char[] pw = "abc".toCharArray();

        check("Hợp lệ -> null", InputValidator.validate(OperationType.ENCRYPT, in, out, pw, "abc".toCharArray()) == null);
        check("Chưa chọn file nguồn", InputValidator.validate(OperationType.ENCRYPT, "  ", out, pw, pw) != null);
        check("Chọn thư mục thay vì file", InputValidator.validate(OperationType.ENCRYPT, dir.toString(), out, pw, pw) != null);
        check("Mật khẩu trống", InputValidator.validate(OperationType.ENCRYPT, in, out, new char[0], new char[0]) != null);
        check("Mật khẩu xác nhận không khớp", InputValidator.validate(OperationType.ENCRYPT, in, out, pw, "xyz".toCharArray()) != null);
        check("Giải mã không cần mật khẩu xác nhận", InputValidator.validate(OperationType.DECRYPT, in, in + ".dec", pw, null) == null);
        check("File rỗng 0 byte bị chặn", InputValidator.validate(OperationType.ENCRYPT, empty.getAbsolutePath(), out, pw, pw) != null);
        check("Thiếu file xuất", InputValidator.validate(OperationType.ENCRYPT, in, "", pw, pw) != null);
        check("Nguồn trùng đích", InputValidator.validate(OperationType.ENCRYPT, in, in, pw, pw) != null);
        check("File nguồn không tồn tại: để tầng I/O xử lý (tình huống 6)",
                InputValidator.validate(OperationType.ENCRYPT, in + ".missing", out, pw, pw) == null);
    }
}
