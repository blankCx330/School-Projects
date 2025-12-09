import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class RecordsPanel extends JPanel {
    private DefaultTableModel model;
    private String username;
    private boolean isAdmin;
    private JTable table;

    public RecordsPanel(String username, boolean isAdmin) {
        this.username = username;
        this.isAdmin = isAdmin;
        setLayout(new BorderLayout());
        model = new DefaultTableModel(new String[]{"用户名", "图书编号"}, 0);
        table = new JTable(model);
        loadRecords();

        JButton refreshButton = new JButton("刷新");
        refreshButton.addActionListener(e -> loadRecords());

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(refreshButton, BorderLayout.SOUTH);
    }

    private void loadRecords() {
        model.setRowCount(0);
        java.util.List<String> lines = FileUtil.readLines("records.txt");
        for (String l : lines) {
            String[] parts = l.split("\\|");
            if (parts.length == 2 && (isAdmin || parts[0].equals(username))) {
                model.addRow(parts);
            }
        }
    }
}