import javax.swing.*;
import java.awt.*;

public class UserInterface extends JFrame {
    public UserInterface(String username) {
        setTitle("用户界面 - " + username);
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        init(username);
        setVisible(true);
    }

    private void init(String username) {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("借阅/归还图书", new BorrowReturnPanel(username));
        tabbedPane.addTab("我的借阅记录", new RecordsPanel(username, false));
        add(tabbedPane);
    }
}