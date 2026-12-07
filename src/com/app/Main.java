package com.app;

import com.app.service.CryptoService;
import com.app.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Điểm khởi chạy ứng dụng (Main-Class của file .jar).
 * Chạy: java -jar FileEncryptionTool.jar
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // dùng giao diện mặc định
            }
            new MainFrame(new CryptoService()).setVisible(true);
        });
    }
}
