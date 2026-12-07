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

/** Panel dùng chung cho tab "Mã hóa" và tab "Giải mã". */
public class OperationPanel extends JPanel {
    private final OperationType type;
    private final CryptoService service;
    private final Runnable onFinished;

    private final JTextField txtInput = new JTextField(32);
    private final JTextField txtOutput = new JTextField(32);
    private final JComboBox<String> cboAlgorithm = new JComboBox<>(EncryptorFactory.names());
    private final JPasswordField pwd = new JPasswordField(20);
    private final JPasswordField pwdConfirm = new JPasswordField(20);
    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private final JButton btnBrowseIn = new JButton("Chọn file...");
    private final JButton btnBrowseOut = new JButton("Lưu thành...");
    private final JButton btnStart;
    private final JButton btnCancel = new JButton("Hủy");
    private final JLabel lblStatus = new JLabel(" ");

    private CryptoWorker task;
    private volatile boolean running;
    private File lastDir;

    public OperationPanel(OperationType type, CryptoService service, Runnable onFinished) {
        this.type = type;
        this.service = service;
        this.onFinished = onFinished;
        this.btnStart = new JButton(type == OperationType.ENCRYPT ? "Bắt đầu mã hóa" : "Bắt đầu giải mã");

        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel form = new JPanel(new GridBagLayout());
        int y = 0;
        addRow(form, y++, "File nguồn:", txtInput, btnBrowseIn);
        addRow(form, y++, "File xuất:", txtOutput, btnBrowseOut);
        addRow(form, y++, "Thuật toán:", cboAlgorithm, null);
        addRow(form, y++, "Mật khẩu:", pwd, null);
        if (type == OperationType.ENCRYPT) addRow(form, y++, "Nhập lại mật khẩu:", pwdConfirm, null);
        add(form, BorderLayout.NORTH);

        progressBar.setStringPainted(true);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttons.add(btnStart);
        buttons.add(btnCancel);
        btnCancel.setEnabled(false);

        JPanel south = new JPanel(new GridLayout(3, 1, 0, 10));
        south.add(progressBar);
        south.add(buttons);
        south.add(lblStatus);
        add(south, BorderLayout.SOUTH);

        btnBrowseIn.addActionListener(e -> chooseInput());
        btnBrowseOut.addActionListener(e -> chooseOutput());
        btnStart.addActionListener(e -> start());
        btnCancel.addActionListener(e -> cancel());
    }

    private void addRow(JPanel p, int y, String label, JComponent field, JComponent extra) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 4, 6, 4);
        c.gridy = y;
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        p.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = (field instanceof JComboBox) ? GridBagConstraints.NONE : GridBagConstraints.HORIZONTAL;
        p.add(field, c);
        if (extra != null) {
            c.gridx = 2;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            p.add(extra, c);
        }
    }

    private void chooseInput() {
        JFileChooser fc = new JFileChooser(lastDir);
        fc.setDialogTitle(type == OperationType.ENCRYPT ? "Chọn file cần mã hóa" : "Chọn file .enc cần giải mã");
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            lastDir = f.getParentFile();
            txtInput.setText(f.getAbsolutePath());
            txtOutput.setText(suggestOutput(f).getAbsolutePath());
        }
    }

    private void chooseOutput() {
        JFileChooser fc = new JFileChooser(lastDir);
        fc.setDialogTitle("Chọn nơi lưu file xuất");
        if (!txtOutput.getText().trim().isEmpty()) fc.setSelectedFile(new File(txtOutput.getText().trim()));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            txtOutput.setText(fc.getSelectedFile().getAbsolutePath());
        }
    }

    /** Tự đặt tên file đầu ra: tailieu.pdf -> tailieu.pdf.enc ; tailieu.pdf.enc -> tailieu.pdf */
    private File suggestOutput(File in) {
        File dir = in.getAbsoluteFile().getParentFile();
        String name = in.getName();
        if (type == OperationType.ENCRYPT) return new File(dir, name + ".enc");
        if (name.toLowerCase().endsWith(".enc") && name.length() > 4) {
            return new File(dir, name.substring(0, name.length() - 4));
        }
        return new File(dir, name + ".dec");
    }

    private void start() {
        String inPath = txtInput.getText().trim();
        if (!inPath.isEmpty() && txtOutput.getText().trim().isEmpty()) {
            txtOutput.setText(suggestOutput(new File(inPath)).getAbsolutePath());
        }
        String outPath = txtOutput.getText().trim();
        char[] password = pwd.getPassword();
        char[] confirm = type == OperationType.ENCRYPT ? pwdConfirm.getPassword() : null;

        String error = InputValidator.validate(type, inPath, outPath, password, confirm);
        if (confirm != null) Arrays.fill(confirm, '\0');
        if (error != null) {
            Arrays.fill(password, '\0');
            JOptionPane.showMessageDialog(this, error, "Thiếu hoặc sai thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        File in = new File(inPath);
        File out = new File(outPath);
        if (out.exists()) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "File đích đã tồn tại:\n" + out.getAbsolutePath() + "\nBạn có muốn ghi đè không?",
                    "Xác nhận ghi đè", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                Arrays.fill(password, '\0');
                return;
            }
        }

        setRunning(true);
        progressBar.setValue(0);
        lblStatus.setText("Đang " + type.label.toLowerCase() + "...");

        String algorithm = (String) cboAlgorithm.getSelectedItem();
        task = service.createTask(type, algorithm, in, out, password, new TaskListener() {
            @Override public void onSuccess(String message) {
                finish(100, "Hoàn tất.");
                JOptionPane.showMessageDialog(OperationPanel.this, message, "Thành công", JOptionPane.INFORMATION_MESSAGE);
            }
            @Override public void onFailure(String message) {
                finish(0, "Thất bại.");
                JOptionPane.showMessageDialog(OperationPanel.this, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
            @Override public void onCancelled(String message) {
                finish(0, message);
                JOptionPane.showMessageDialog(OperationPanel.this, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        task.addPropertyChangeListener(evt -> {
            if ("progress".equals(evt.getPropertyName()) && running) {
                progressBar.setValue((Integer) evt.getNewValue());
            }
        });
        task.execute();
    }

    private void cancel() {
        if (task != null && !task.isDone()) {
            btnCancel.setEnabled(false);
            task.cancel(true);                                          // ngắt luồng nền
        }
    }

    private void finish(int progress, String status) {
        running = false;
        progressBar.setValue(progress);
        lblStatus.setText(status);
        setControlsEnabled(true);
        btnCancel.setEnabled(false);
        onFinished.run();
    }

    private void setRunning(boolean value) {
        running = value;
        setControlsEnabled(!value);
        btnCancel.setEnabled(value);
    }

    private void setControlsEnabled(boolean enabled) {
        txtInput.setEnabled(enabled);
        txtOutput.setEnabled(enabled);
        cboAlgorithm.setEnabled(enabled);
        pwd.setEnabled(enabled);
        pwdConfirm.setEnabled(enabled);
        btnBrowseIn.setEnabled(enabled);
        btnBrowseOut.setEnabled(enabled);
        btnStart.setEnabled(enabled);
    }
}
