import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.io.*;

public class BooksPanel extends JPanel {
    private DefaultTableModel model;
    private JTable table;
    private JTextField searchField;

    public BooksPanel() {
        setLayout(new BorderLayout());
        model = new DefaultTableModel(new String[]{"编号", "书名", "作者", "出版社", "价格", "库存"}, 0);
        table = new JTable(model);
        loadBooks("");

        JPanel topPanel = new JPanel(new BorderLayout());
        searchField = new JTextField();
        JButton searchButton = new JButton("搜索");
        searchButton.addActionListener(e -> loadBooks(searchField.getText().trim()));
        topPanel.add(searchField, BorderLayout.CENTER);
        topPanel.add(searchButton, BorderLayout.EAST);

        JPanel buttonPanel = new JPanel();
        JButton addButton = new JButton("添加");
        JButton deleteButton = new JButton("删除");
        JButton editButton = new JButton("修改");
        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(editButton);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addBook());
        deleteButton.addActionListener(e -> deleteBook());
        editButton.addActionListener(e -> editBook());
    }

    private void loadBooks(String keyword) {
        model.setRowCount(0);
        java.util.List<String> lines = FileUtil.readLines("books.txt");
        for (String l : lines) {
            if (keyword.isEmpty() || l.contains(keyword)) {
                model.addRow(l.split("\\|"));
            }
        }
    }

    private void addBook() {
        JTextField[] fields = new JTextField[6];
        JPanel panel = new JPanel(new GridLayout(6, 2));
        String[] labels = {"编号", "书名", "作者", "出版社", "价格", "库存"};
        for (int i = 0; i < fields.length; i++) {
            panel.add(new JLabel(labels[i]));
            fields[i] = new JTextField();
            panel.add(fields[i]);
        }
        int result = JOptionPane.showConfirmDialog(null, panel, "添加图书", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String line = String.join("|", Arrays.stream(fields).map(JTextField::getText).toArray(String[]::new));
            java.util.List<String> lines = FileUtil.readLines("books.txt");
            lines.add(line);
            FileUtil.writeLines("books.txt", lines);
            loadBooks("");
        }
    }

    private void deleteBook() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            String bookId = model.getValueAt(row, 0).toString();
            java.util.List<String> lines = FileUtil.readLines("books.txt");
            lines.removeIf(line -> line.startsWith(bookId + "|"));
            FileUtil.writeLines("books.txt", lines);
            loadBooks("");
        }
    }

    private void editBook() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            JTextField[] fields = new JTextField[6];
            JPanel panel = new JPanel(new GridLayout(6, 2));
            String[] labels = {"编号", "书名", "作者", "出版社", "价格", "库存"};
            for (int i = 0; i < fields.length; i++) {
                fields[i] = new JTextField(model.getValueAt(row, i).toString());
                panel.add(new JLabel(labels[i]));
                panel.add(fields[i]);
            }
            int result = JOptionPane.showConfirmDialog(null, panel, "修改图书", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION) {
                String bookId = model.getValueAt(row, 0).toString();
                java.util.List<String> lines = FileUtil.readLines("books.txt");
                lines.removeIf(line -> line.startsWith(bookId + "|"));
                String newLine = String.join("|", Arrays.stream(fields).map(JTextField::getText).toArray(String[]::new));
                lines.add(newLine);
                FileUtil.writeLines("books.txt", lines);
                loadBooks("");
            }
        }
    }
}