import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.io.*;

public class BorrowReturnPanel extends JPanel {
    private String username;
    private DefaultTableModel model;
    private JTable table;

    public BorrowReturnPanel(String username) {
        this.username = username;
        setLayout(new BorderLayout());
        model = new DefaultTableModel(new String[]{"编号", "书名", "作者", "出版社", "价格", "库存"}, 0);
        table = new JTable(model);
        loadBooks();

        JButton borrowButton = new JButton("借阅");
        JButton returnButton = new JButton("归还");

        borrowButton.addActionListener(e -> borrowBook());
        returnButton.addActionListener(e -> returnBook());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(borrowButton);
        buttonPanel.add(returnButton);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadBooks() {
        model.setRowCount(0);
        java.util.List<String> lines = FileUtil.readLines("books.txt");
        for (String l : lines) {
            model.addRow(l.split("\\|"));
        }
    }

    private void borrowBook() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            int stock = Integer.parseInt(model.getValueAt(row, 5).toString());
            if (stock > 0) {
                String bookId = model.getValueAt(row, 0).toString();
                FileUtil.readLines("records.txt").add(username + "|" + bookId);
                java.util.List<String> lines = FileUtil.readLines("records.txt");
                lines.add(username + "|" + bookId);
                FileUtil.writeLines("records.txt", lines);

                java.util.List<String> books = FileUtil.readLines("books.txt");
                for (int i = 0; i < books.size(); i++) {
                    if (books.get(i).startsWith(bookId + "|")) {
                        String[] parts = books.get(i).split("\\|");
                        parts[5] = String.valueOf(Integer.parseInt(parts[5]) - 1);
                        books.set(i, String.join("|", parts));
                        break;
                    }
                }
                FileUtil.writeLines("books.txt", books);
                loadBooks();
            }
        }
    }

    private void returnBook() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            String bookId = model.getValueAt(row, 0).toString();
            java.util.List<String> records = FileUtil.readLines("records.txt");
            boolean removed = records.remove(username + "|" + bookId);
            if (removed) {
                FileUtil.writeLines("records.txt", records);
                java.util.List<String> books = FileUtil.readLines("books.txt");
                for (int i = 0; i < books.size(); i++) {
                    if (books.get(i).startsWith(bookId + "|")) {
                        String[] parts = books.get(i).split("\\|");
                        parts[5] = String.valueOf(Integer.parseInt(parts[5]) + 1);
                        books.set(i, String.join("|", parts));
                        break;
                    }
                }
                FileUtil.writeLines("books.txt", books);
                loadBooks();
            } else {
                JOptionPane.showMessageDialog(this, "未借阅该书，无法归还");
            }
        }
    }
}