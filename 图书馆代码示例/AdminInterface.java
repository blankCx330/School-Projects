import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class AdminInterface extends JFrame {
    public AdminInterface(String username) {
        setTitle("管理员界面 - " + username);
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        init(username);
        setVisible(true);
    }

    private void init(String username) {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("图书信息管理", new BooksPanel());
        tabbedPane.addTab("借阅记录查看", new RecordsPanel(username, true));
        add(tabbedPane);
    }
}