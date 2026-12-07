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

/** Tab "Lịch sử": hiển thị nhật ký lên JTable. */
public class HistoryPanel extends JPanel {
    private final CryptoService service;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Thời gian", "Tên file", "Thao tác", "Thuật toán", "Kích thước", "Trạng thái"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public HistoryPanel(CryptoService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 8));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        JTable table = new JTable(model);
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);
        table.getColumnModel().getColumn(0).setPreferredWidth(150);
        table.getColumnModel().getColumn(1).setPreferredWidth(240);
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean sel,
                                                           boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, sel, focus, row, col);
                if (!sel) {
                    String s = String.valueOf(value);
                    c.setForeground("SUCCESS".equals(s) ? new Color(0, 128, 0)
                            : "FAILED".equals(s) ? new Color(190, 0, 0) : new Color(200, 120, 0));
                }
                return c;
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton btnRefresh = new JButton("Làm mới");
        JButton btnClear = new JButton("Xóa lịch sử");
        btnRefresh.addActionListener(e -> refresh());
        btnClear.addActionListener(e -> {
            int c = JOptionPane.showConfirmDialog(this, "Xóa toàn bộ lịch sử?", "Xác nhận",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (c == JOptionPane.YES_OPTION) { service.clearHistory(); refresh(); }
        });
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bottom.add(btnRefresh);
        bottom.add(btnClear);
        bottom.add(new JLabel("File log: " + service.getLogPath()));
        add(bottom, BorderLayout.SOUTH);

        refresh();
    }

    public void refresh() {
        model.setRowCount(0);
        List<LogEntry> entries = service.getHistory();
        Collections.reverse(entries);                                   // mới nhất lên đầu
        for (LogEntry e : entries) {
            model.addRow(new Object[]{e.time, e.fileName, e.operation, e.algorithm,
                    LogEntry.formatSize(e.sizeBytes), e.status});
        }
    }
}
