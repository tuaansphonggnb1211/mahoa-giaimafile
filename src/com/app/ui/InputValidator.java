package com.app.ui;

import com.app.crypto.EncryptorFactory;
import com.app.service.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

// Thành viên 4 - feature/swing-ui | package com.app.ui

/** Kiểm tra đầu vào trước khi chạy SwingWorker: trả về thông báo lỗi hoặc null nếu hợp lệ. */
public final class InputValidator {
    private InputValidator() { }

    public static String validate(OperationType type, String inPath, String outPath,
                           char[] password, char[] confirm) {
        if (inPath == null || inPath.trim().isEmpty()) return "Vui lòng chọn file nguồn.";
        File in = new File(inPath.trim());
        if (in.isDirectory()) return "Vui lòng chọn một file, không phải thư mục.";
        if (password == null || password.length == 0) return "Mật khẩu không được để trống.";
        if (type == OperationType.ENCRYPT && confirm != null && !Arrays.equals(password, confirm)) {
            return "Mật khẩu xác nhận không khớp.";
        }
        // Nếu file không tồn tại thì để tầng I/O ném FileNotFoundException (tình huống 6).
        if (in.exists() && in.length() == 0) return "File nguồn rỗng (0 byte), không thể xử lý.";
        if (outPath == null || outPath.trim().isEmpty()) return "Vui lòng chọn file xuất.";
        if (in.getAbsoluteFile().equals(new File(outPath.trim()).getAbsoluteFile())) {
            return "File nguồn và file đích không được trùng nhau.";
        }
        return null;
    }
}
