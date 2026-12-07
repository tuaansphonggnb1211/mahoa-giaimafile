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

/** Cửa sổ chính: JFrame + JTabbedPane (Mã hóa / Giải mã / Lịch sử). */
public class MainFrame extends JFrame {
    public MainFrame(CryptoService service) {
        super("File Encryption Tool - AES / DES (CBC, PKCS5Padding, PBKDF2, SHA-256)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        HistoryPanel history = new HistoryPanel(service);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Mã hóa", new OperationPanel(OperationType.ENCRYPT, service, history::refresh));
        tabs.addTab("Giải mã", new OperationPanel(OperationType.DECRYPT, service, history::refresh));
        tabs.addTab("Lịch sử", history);
        tabs.addChangeListener(e -> { if (tabs.getSelectedComponent() == history) history.refresh(); });

        setContentPane(tabs);
        setSize(780, 440);
        setMinimumSize(new Dimension(700, 400));
        setLocationRelativeTo(null);
    }
}
