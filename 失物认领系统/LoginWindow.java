import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;

public class LoginWindow extends JFrame {
    public LoginWindow() {

        //登录窗口大小及属性设置
        setTitle("认领系统登录");
        setSize( 400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initialize();
        setVisible(true);
    }
    void initialize() {
        //创建面板及布局
        JPanel panel = new JPanel(new GridLayout(6, 1));
        JLabel titLabel = new JLabel("失物认领系统");
        JLabel userText = new JLabel("用户名:");
        JLabel passText = new JLabel("密码:");
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JButton loginButton = new JButton("登录");

        //设置字体
        titLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        userText.setFont(new Font("微软雅黑", Font.PLAIN, 18));
        passText.setFont(new Font("微软雅黑", Font.PLAIN, 18));
        userField.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        passField.setFont(new Font("微软雅黑", Font.PLAIN, 16));

        //添加组件到面板
        panel.add(titLabel);
        panel.add(userText);
        panel.add(userField);
        panel.add(passText);
        panel.add(passField);
        panel.add(loginButton);

        add(panel);

        //登录按钮事件处理
        loginButton.addActionListener(e -> {
            String username = userField.getText();
            String password = new String(passField.getPassword());
            int authResult = authenticate(username, password);
            if (authResult == 1) {
                JOptionPane.showMessageDialog(this, "管理员登录成功！");
                new AdminWindow();
                this.dispose();
            } else if (authResult == 2) {
                JOptionPane.showMessageDialog(this, "用户登录成功！");
                new UserWindow(username);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "用户名或密码错误，请重试。");
            }
        });
    }

    //验证用户名和密码
    private int authenticate(String username, String password) {
        try {
            BufferedReader reader = new BufferedReader(new FileReader("users.txt"));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts[0].equals(username) && parts[1].equals(password)) {
                    reader.close();
                    if(parts[2].equals("admin")) {
                        return 1; // 管理员
                    } else {
                        return 2; // 普通用户
                    }
                }
            }
        } catch (FileNotFoundException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        return 0;
    }
}
