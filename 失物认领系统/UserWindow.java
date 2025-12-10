// import javax.swing.*;
// import javax.swing.table.DefaultTableModel;
// import java.awt.*;
// import java.awt.event.ActionEvent;
// import java.awt.event.ActionListener;
// import java.io.*;
// import java.nio.charset.StandardCharsets;
// import java.text.SimpleDateFormat;
// import java.util.ArrayList;
// import java.util.Date;
// import java.util.List;

// // 数据模型类
// class LostFoundItem {
//     private String title;
//     private String time;
//     private String publisher;
//     private String status;

//     public LostFoundItem(String title, String time, String publisher, String status) {
//         this.title = title;
//         this.time = time;
//         this.publisher = publisher;
//         this.status = status;
//     }

//     // Getter和Setter方法
//     public String getTitle() { return title; }
//     public void setTitle(String title) { this.title = title; }

//     public String getTime() { return time; }
//     public void setTime(String time) { this.time = time; }

//     public String getPublisher() { return publisher; }
//     public void setPublisher(String publisher) { this.publisher = publisher; }

//     public String getStatus() { return status; }
//     public void setStatus(String status) { this.status = status; }
// }

// public class UserWindow extends JFrame {
//     private DefaultTableModel tableModel;
//     private List<LostFoundItem> itemList = new ArrayList<>();
//     private JTextField currentUserField; // 当前登录用户
//     private JTextField titleField; // 物品名称输入框
//     private JTable table; // 物品表格

//     public UserWindow(String currentUser) {
//         // 创建当前用户文本框
//         this.currentUserField = new JTextField(currentUser);
//         currentUserField.setEditable(false);

//         setTitle("校园失物招领系统 - 用户端");
//         setSize(800, 600);
//         setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//         setLocationRelativeTo(null);

//         initialize();
//         setVisible(true);
//         loadData();
//     }

//     void initialize() {
//         JPanel mainPanel = new JPanel(new BorderLayout());

//         // 顶部操作面板
//         JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));

//         // 第一行：发布和搜索
//         JPanel actionPanel = new JPanel(new GridLayout(1, 2));

//         // 发布信息面板
//         JPanel publishPanel = new JPanel();
//         publishPanel.add(new JLabel("物品名称:"));
//         titleField = new JTextField(20);
//         publishPanel.add(titleField);
//         publishPanel.add(new JLabel("发布人:"));
//         JTextField publisherField = new JTextField(20);
//         publisherField.setText(currentUserField.getText()); // 自动填充当前用户
//         publisherField.setEditable(false); // 禁止修改发布人
//         publishPanel.add(publisherField);
//         JButton publishBtn = new JButton("发布失物");
//         publishBtn.addActionListener(e -> publishItem(titleField.getText(), publisherField.getText()));
//         publishPanel.add(publishBtn);

//         // 搜索面板
//         JPanel searchPanel = new JPanel();
//         searchPanel.add(new JLabel("搜索关键词:"));
//         JTextField searchField = new JTextField(20);
//         searchPanel.add(searchField);
//         JButton searchBtn = new JButton("搜索");
//         searchBtn.addActionListener(e -> searchItems(searchField.getText()));
//         searchPanel.add(searchBtn);

//         actionPanel.add(publishPanel);
//         actionPanel.add(searchPanel);

//         // 第二行：申请认领按钮
//         JPanel claimPanel = new JPanel();
//         JButton claimBtn = new JButton("申请认领选中的物品");
//         claimBtn.addActionListener(e -> claimSelectedItem());
//         claimPanel.add(claimBtn);

//         topPanel.add(actionPanel);
//         topPanel.add(claimPanel);

//         // 中央表格面板
//         tableModel = new DefaultTableModel(
//                 new Object[]{"物品名称", "发布时间", "发布人", "状态"}, 0);
//         table = new JTable(tableModel);
//         JScrollPane scrollPane = new JScrollPane(table);

//         // 添加右键菜单
//         JPopupMenu popupMenu = new JPopupMenu();
//         JMenuItem refreshItem = new JMenuItem("刷新列表");
//         refreshItem.addActionListener(e -> loadData());
//         popupMenu.add(refreshItem);
        
//         // 为表格添加鼠标右键支持
//         table.setComponentPopupMenu(popupMenu);

//         mainPanel.add(topPanel, BorderLayout.NORTH);
//         mainPanel.add(scrollPane, BorderLayout.CENTER);
        
//         // 底部状态栏
//         JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
//         bottomPanel.add(new JLabel("当前用户: "));
//         bottomPanel.add(currentUserField);
//         mainPanel.add(bottomPanel, BorderLayout.SOUTH);

//         setContentPane(mainPanel);
//     }

//     // 加载数据 - 修改：使用UTF-8编码读取文件
//     private void loadData() {
//         itemList.clear(); // 清空现有数据
        
//         File file = new File("lostfound.txt");
//         if (!file.exists()) {
//             // 如果文件不存在，创建空文件
//             try {
//                 file.createNewFile();
//                 System.out.println("创建新的lostfound.txt文件");
//             } catch (IOException e) {
//                 JOptionPane.showMessageDialog(this, "创建文件失败：" + e.getMessage());
//                 return;
//             }
//         }
        
//         try (BufferedReader br = new BufferedReader(
//                 new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            
//             String line;
//             int lineCount = 0;
//             while ((line = br.readLine()) != null) {
//                 lineCount++;
//                 line = line.trim();
                
//                 if (line.isEmpty()) {
//                     continue; // 跳过空行
//                 }
                
//                 String[] parts = line.split("\\|");
//                 if (parts.length >= 4) {
//                     LostFoundItem item = new LostFoundItem(
//                             parts[0], // 名称
//                             parts[1], // 时间
//                             parts[2], // 发布人
//                             parts[3]  // 状态
//                     );
//                     itemList.add(item);
//                 } else {
//                     System.err.println("警告：第" + lineCount + "行数据格式错误，已跳过: " + line);
//                 }
//             }
            
//             refreshTable();
//             System.out.println("成功加载 " + itemList.size() + " 条数据");
            
//         } catch (IOException e) {
//             JOptionPane.showMessageDialog(this, "数据加载失败：" + e.getMessage(), 
//                                          "错误", JOptionPane.ERROR_MESSAGE);
//         }
//     }

//     // 刷新表格
//     private void refreshTable() {
//         tableModel.setRowCount(0);
//         for (LostFoundItem item : itemList) {
//             tableModel.addRow(new Object[]{
//                     item.getTitle(),
//                     item.getTime(),
//                     item.getPublisher(),
//                     item.getStatus()
//             });
//         }
//     }

//     // 发布失物 - 修改：使用UTF-8编码写入文件，并重写整个文件
//     private void publishItem(String title, String publisher) {
//         if (title == null || title.trim().isEmpty()) {
//             JOptionPane.showMessageDialog(this, "物品名称不能为空！", 
//                                          "错误", JOptionPane.ERROR_MESSAGE);
//             return;
//         }
        
//         title = title.trim();
        
//         // 检查物品是否已存在
//         for (LostFoundItem item : itemList) {
//             if (item.getTitle().equals(title)) {
//                 int result = JOptionPane.showConfirmDialog(this, 
//                         "物品 '" + title + "' 已存在，是否继续添加？",
//                         "确认", JOptionPane.YES_NO_OPTION);
//                 if (result != JOptionPane.YES_OPTION) {
//                     return;
//                 }
//                 break;
//             }
//         }

//         String currentTime = new SimpleDateFormat("MM-dd HH:mm").format(new Date());
//         LostFoundItem newItem = new LostFoundItem(title, currentTime, publisher, "未认领");
//         itemList.add(newItem);

//         try (BufferedWriter bw = new BufferedWriter(
//                 new OutputStreamWriter(new FileOutputStream("lostfound.txt"), StandardCharsets.UTF_8))) {
            
//             // 写入所有数据，包括新添加的
//             for (LostFoundItem item : itemList) {
//                 String line = String.format("%s|%s|%s|%s", 
//                         item.getTitle(), 
//                         item.getTime(), 
//                         item.getPublisher(), 
//                         item.getStatus());
//                 bw.write(line);
//                 bw.newLine();
//             }
            
//             // 清空输入框
//             titleField.setText("");
            
//             JOptionPane.showMessageDialog(this, "发布成功！物品已添加到列表中。");
            
//         } catch (IOException e) {
//             JOptionPane.showMessageDialog(this, "保存失败：" + e.getMessage(), 
//                                          "错误", JOptionPane.ERROR_MESSAGE);
//             // 如果保存失败，移除刚才添加的项目
//             itemList.remove(newItem);
//         }

//         refreshTable();
//     }

//     // 搜索功能
//     private void searchItems(String keyword) {
//         if (keyword == null || keyword.trim().isEmpty()) {
//             JOptionPane.showMessageDialog(this, "请输入搜索关键词", 
//                                          "提示", JOptionPane.INFORMATION_MESSAGE);
//             return;
//         }
        
//         keyword = keyword.trim().toLowerCase();
//         List<LostFoundItem> results = new ArrayList<>();
        
//         for (LostFoundItem item : itemList) {
//             if (item.getTitle().toLowerCase().contains(keyword) || 
//                 item.getPublisher().toLowerCase().contains(keyword) ||
//                 item.getStatus().toLowerCase().contains(keyword)) {
//                 results.add(item);
//             }
//         }
        
//         if (results.isEmpty()) {
//             JOptionPane.showMessageDialog(this, "未找到匹配的物品", 
//                                          "搜索结果", JOptionPane.INFORMATION_MESSAGE);
//         } else {
//             showSearchResults(results);
//         }
//     }

//     // 显示搜索结果
//     private void showSearchResults(List<LostFoundItem> results) {
//         DefaultTableModel tempModel = new DefaultTableModel(
//                 new Object[]{"物品名称", "发布时间", "发布人", "状态"}, 0);
        
//         for (LostFoundItem item : results) {
//             tempModel.addRow(new Object[]{
//                     item.getTitle(),
//                     item.getTime(),
//                     item.getPublisher(),
//                     item.getStatus()
//             });
//         }
        
//         JTable resultTable = new JTable(tempModel);
//         resultTable.setAutoCreateRowSorter(true); // 启用排序
        
//         JScrollPane scrollPane = new JScrollPane(resultTable);
//         scrollPane.setPreferredSize(new Dimension(500, 300));
        
//         JOptionPane.showMessageDialog(this, scrollPane, 
//                                      "搜索结果 (" + results.size() + " 条)", JOptionPane.PLAIN_MESSAGE);
//     }
    
//     // 申请认领选中的物品
//     private void claimSelectedItem() {
//         int selectedRow = table.getSelectedRow();
        
//         if (selectedRow == -1) {
//             JOptionPane.showMessageDialog(this, "请先选择一个要认领的物品", 
//                                          "提示", JOptionPane.INFORMATION_MESSAGE);
//             return;
//         }
        
//         // 获取选中的物品
//         LostFoundItem selectedItem = itemList.get(selectedRow);
        
//         // 检查物品状态
//         String currentStatus = selectedItem.getStatus();
//         String itemName = selectedItem.getTitle();
        
//         if ("已认领".equals(currentStatus)) {
//             JOptionPane.showMessageDialog(this, "物品 '" + itemName + "' 已经被认领，无法再次认领", 
//                                          "认领失败", JOptionPane.WARNING_MESSAGE);
//             return;
//         }
        
//         if (!"审核中".equals(currentStatus)) {
//             JOptionPane.showMessageDialog(this, "物品 '" + itemName + "' 尚未通过审核，无法认领\n当前状态: " + currentStatus, 
//                                          "认领失败", JOptionPane.WARNING_MESSAGE);
//             return;
//         }
        
//         // 确认认领
//         int result = JOptionPane.showConfirmDialog(this, 
//                 "确认要认领物品 '" + itemName + "' 吗？\n发布人: " + selectedItem.getPublisher(),
//                 "确认认领", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        
//         if (result == JOptionPane.YES_OPTION) {
//             // 更新物品状态为"已认领"
//             selectedItem.setStatus("已认领");
            
//             // 保存到文件
//             try (BufferedWriter bw = new BufferedWriter(
//                     new OutputStreamWriter(new FileOutputStream("lostfound.txt"), StandardCharsets.UTF_8))) {
                
//                 for (LostFoundItem item : itemList) {
//                     String line = String.format("%s|%s|%s|%s", 
//                             item.getTitle(), 
//                             item.getTime(), 
//                             item.getPublisher(), 
//                             item.getStatus());
//                     bw.write(line);
//                     bw.newLine();
//                 }
                
//                 JOptionPane.showMessageDialog(this, "认领成功！物品 '" + itemName + "' 已标记为已认领", 
//                                              "认领成功", JOptionPane.INFORMATION_MESSAGE);
                
//             } catch (IOException e) {
//                 JOptionPane.showMessageDialog(this, "保存失败：" + e.getMessage(), 
//                                              "错误", JOptionPane.ERROR_MESSAGE);
//                 // 回滚状态
//                 selectedItem.setStatus("审核中");
//             }
            
//             refreshTable();
//         }
//     }

// }

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

// 失物信息类
class LostFoundItem {
    private String title;       // 物品标题
    private String description; // 物品描述
    private String time;        // 发布时间
    private String publisher;   // 发布者
    private String status;      // 状态

    public LostFoundItem(String title, String description, String time, String publisher, String status) {
        this.title = title;
        this.description = description;
        this.time = time;
        this.publisher = publisher;
        this.status = status;
    }

    // Getter和Setter方法
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

// 用户窗口类
public class UserWindow extends JFrame {
    private DefaultTableModel tableModel;
    private List<LostFoundItem> itemList = new ArrayList<>();
    private JTextField titleField;       // 物品标题输入框
    private JTextArea descriptionArea;   // 物品描述输入框
    private String currentUser;          // 当前登录用户
    
    public UserWindow(String username) {
        this.currentUser = username;
        
        setTitle("校园失物招领系统 - 用户端 (用户: " + currentUser + ")");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initialize();
        setVisible(true);
        loadData();
    }
    
    private void initialize() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 顶部操作面板
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        
        // 第一行：发布信息表单
        JPanel publishPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        publishPanel.setBorder(BorderFactory.createTitledBorder("发布失物/拾物信息"));
        
        publishPanel.add(new JLabel("物品标题:"));
        titleField = new JTextField();
        publishPanel.add(titleField);
        
        publishPanel.add(new JLabel("物品描述:"));
        descriptionArea = new JTextArea(3, 20);
        descriptionArea.setLineWrap(true);
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        publishPanel.add(descScroll);
        
        JButton publishBtn = new JButton("发布信息");
        publishBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                publishItem();
            }
        });
        publishPanel.add(new JLabel()); // 占位
        publishPanel.add(publishBtn);
        
        // 第二行：搜索和操作面板
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionPanel.setBorder(BorderFactory.createTitledBorder("操作功能"));
        
        // 搜索部分
        actionPanel.add(new JLabel("搜索关键词:"));
        JTextField searchField = new JTextField(20);
        actionPanel.add(searchField);
        
        JButton searchBtn = new JButton("搜索");
        searchBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchItems(searchField.getText());
            }
        });
        actionPanel.add(searchBtn);
        
        JButton refreshBtn = new JButton("刷新列表");
        refreshBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadData();
            }
        });
        actionPanel.add(refreshBtn);
        
        JButton claimBtn = new JButton("申请认领选中的物品");
        claimBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                claimSelectedItem();
            }
        });
        actionPanel.add(claimBtn);
        
        topPanel.add(publishPanel);
        topPanel.add(actionPanel);
        
        // 中央表格面板
        tableModel = new DefaultTableModel(
                new Object[]{"物品标题", "物品描述", "发布时间", "发布人", "状态"}, 0);
        JTable table = new JTable(tableModel);
        table.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("物品列表"));
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        setContentPane(mainPanel);
    }
    
    // 加载数据
    private void loadData() {
        itemList.clear();
        
        File file = new File("lostfound.txt");
        if (!file.exists()) {
            try {
                file.createNewFile();
                System.out.println("创建新的lostfound.txt文件");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "创建文件失败：" + e.getMessage());
                return;
            }
        }
        
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            
            String line;
            int lineCount = 0;
            while ((line = br.readLine()) != null) {
                lineCount++;
                line = line.trim();
                
                if (line.isEmpty()) {
                    continue;
                }
                
                String[] parts = line.split("\\|");
                if (parts.length >= 5) {
                    LostFoundItem item = new LostFoundItem(
                            parts[0], // 标题
                            parts[1], // 描述
                            parts[2], // 时间
                            parts[3], // 发布人
                            parts[4]  // 状态
                    );
                    itemList.add(item);
                } else {
                    System.err.println("警告：第" + lineCount + "行数据格式错误，已跳过: " + line);
                }
            }
            
            refreshTable();
            System.out.println("成功加载 " + itemList.size() + " 条数据");
            
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "数据加载失败：" + e.getMessage(), 
                                         "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // 刷新表格
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (LostFoundItem item : itemList) {
            tableModel.addRow(new Object[]{
                    item.getTitle(),
                    item.getDescription(),
                    item.getTime(),
                    item.getPublisher(),
                    item.getStatus()
            });
        }
    }
    
    // 发布物品
    private void publishItem() {
        String title = titleField.getText().trim();
        String description = descriptionArea.getText().trim();
        
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "物品标题不能为空！", 
                                         "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (description.isEmpty()) {
            JOptionPane.showMessageDialog(this, "物品描述不能为空！", 
                                         "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // 检查物品是否已存在
        for (LostFoundItem item : itemList) {
            if (item.getTitle().equals(title) && item.getPublisher().equals(currentUser)) {
                int result = JOptionPane.showConfirmDialog(this, 
                        "您已发布过物品 '" + title + "'，是否继续添加？",
                        "确认", JOptionPane.YES_NO_OPTION);
                if (result != JOptionPane.YES_OPTION) {
                    return;
                }
                break;
            }
        }
        
        String currentTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        LostFoundItem newItem = new LostFoundItem(title, description, currentTime, 
                                                  currentUser, "未审核");
        itemList.add(newItem);
        
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream("lostfound.txt", true), StandardCharsets.UTF_8))) {
            
            // 以追加模式写入新数据
            String line = String.format("%s|%s|%s|%s|%s", 
                    newItem.getTitle(), 
                    newItem.getDescription(),
                    newItem.getTime(), 
                    newItem.getPublisher(), 
                    newItem.getStatus());
            bw.write(line);
            bw.newLine();
            
            // 清空输入框
            titleField.setText("");
            descriptionArea.setText("");
            
            JOptionPane.showMessageDialog(this, "发布成功！物品已提交等待管理员审核。", 
                                         "成功", JOptionPane.INFORMATION_MESSAGE);
            
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "保存失败：" + e.getMessage(), 
                                         "错误", JOptionPane.ERROR_MESSAGE);
            // 如果保存失败，移除刚才添加的项目
            itemList.remove(newItem);
        }
        
        loadData(); // 重新加载数据
    }
    
    // 搜索功能
    private void searchItems(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入搜索关键词", 
                                         "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        keyword = keyword.trim().toLowerCase();
        List<LostFoundItem> results = new ArrayList<>();
        
        for (LostFoundItem item : itemList) {
            if (item.getTitle().toLowerCase().contains(keyword) || 
                item.getDescription().toLowerCase().contains(keyword) ||
                item.getPublisher().toLowerCase().contains(keyword) ||
                item.getStatus().toLowerCase().contains(keyword)) {
                results.add(item);
            }
        }
        
        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(this, "未找到匹配的物品", 
                                         "搜索结果", JOptionPane.INFORMATION_MESSAGE);
        } else {
            showSearchResults(results);
        }
    }
    
    // 显示搜索结果
    private void showSearchResults(List<LostFoundItem> results) {
        DefaultTableModel tempModel = new DefaultTableModel(
                new Object[]{"物品标题", "物品描述", "发布时间", "发布人", "状态"}, 0);
        
        for (LostFoundItem item : results) {
            tempModel.addRow(new Object[]{
                    item.getTitle(),
                    item.getDescription(),
                    item.getTime(),
                    item.getPublisher(),
                    item.getStatus()
            });
        }
        
        JTable resultTable = new JTable(tempModel);
        resultTable.setRowHeight(25);
        resultTable.setAutoCreateRowSorter(true);
        
        JScrollPane scrollPane = new JScrollPane(resultTable);
        scrollPane.setPreferredSize(new Dimension(700, 400));
        
        JOptionPane.showMessageDialog(this, scrollPane, 
                                     "搜索结果 (" + results.size() + " 条)", JOptionPane.PLAIN_MESSAGE);
    }
    
    // 申请认领选中的物品
    private void claimSelectedItem() {
        int selectedRow = -1;
        JTable table = (JTable) ((JScrollPane) getContentPane().getComponent(1)).getViewport().getView();
        selectedRow = table.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个要认领的物品", 
                                         "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        LostFoundItem selectedItem = itemList.get(selectedRow);
        String currentStatus = selectedItem.getStatus();
        String itemName = selectedItem.getTitle();
        
        if ("已认领".equals(currentStatus)) {
            JOptionPane.showMessageDialog(this, "物品 '" + itemName + "' 已经被认领，无法再次认领", 
                                         "认领失败", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (!"审核通过".equals(currentStatus)) {
            JOptionPane.showMessageDialog(this, "物品 '" + itemName + "' 尚未通过审核，无法认领\n当前状态: " + currentStatus, 
                                         "认领失败", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int result = JOptionPane.showConfirmDialog(this, 
                "确认要认领物品 '" + itemName + "' 吗？\n发布人: " + selectedItem.getPublisher(),
                "确认认领", JOptionPane.YES_NO_OPTION, 
                JOptionPane.QUESTION_MESSAGE);
        
        if (result == JOptionPane.YES_OPTION) {
            selectedItem.setStatus("认领待审核");
            
            try (BufferedWriter bw = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream("lostfound.txt"), StandardCharsets.UTF_8))) {
                
                for (LostFoundItem item : itemList) {
                    String line = String.format("%s|%s|%s|%s|%s", 
                            item.getTitle(), 
                            item.getDescription(),
                            item.getTime(), 
                            item.getPublisher(), 
                            item.getStatus());
                    bw.write(line);
                    bw.newLine();
                }
                
                JOptionPane.showMessageDialog(this, "认领申请已提交，等待管理员审核！", 
                                             "申请成功", JOptionPane.INFORMATION_MESSAGE);
                
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "保存失败：" + e.getMessage(), 
                                             "错误", JOptionPane.ERROR_MESSAGE);
                selectedItem.setStatus("审核通过");
            }
            
            loadData();
        }
    }
}
