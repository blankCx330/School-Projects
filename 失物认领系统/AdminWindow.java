// import javax.swing.*;
// import java.awt.*;
// import java.awt.event.ActionEvent;
// import java.awt.event.ActionListener;
// import java.io.*;
// import java.nio.charset.StandardCharsets;
// import java.util.ArrayList;
// import java.util.List;

// // 失物信息类
// class LostItem {
//     private String itemName; // 失物名称
//     private String description; // 失物描述
//     private boolean isVerified; // 是否已审核
//     private boolean isClaimed; // 是否已被认领
//     private String date; // 新增：日期字段
//     private String publisher; // 新增：发布人字段
//     private String fileStatus; // 新增：文件中的状态字段

//     // 构造方法 - 修改：添加文件格式的构造方法
//     public LostItem(String itemName, String description) {
//         this.itemName = itemName;
//         this.description = description;
//         this.isVerified = false;
//         this.isClaimed = false;
//         this.date = "";
//         this.publisher = "";
//         this.fileStatus = "未认领";
//     }
    
//     // 新增：文件格式构造方法
//     public LostItem(String itemName, String date, String publisher, String fileStatus) {
//         this.itemName = itemName;
//         this.description = "从文件加载的失物信息"; // 默认描述
//         this.date = date;
//         this.publisher = publisher;
//         this.fileStatus = fileStatus;
        
//         // 根据文件状态设置审核和认领状态
//         if ("已认领".equals(fileStatus)) {
//             this.isVerified = true;
//             this.isClaimed = true;
//         } else if ("审核中".equals(fileStatus)) {
//             this.isVerified = true;
//             this.isClaimed = false;
//         } else {
//             this.isVerified = false;
//             this.isClaimed = false;
//         }
//     }

//     // 获取失物名称
//     public String getItemName() {
//         return itemName;
//     }

//     // 获取失物描述
//     public String getDescription() {
//         return description;
//     }
    
//     // 获取日期
//     public String getDate() {
//         return date;
//     }
    
//     // 获取发布人
//     public String getPublisher() {
//         return publisher;
//     }
    
//     // 获取文件状态
//     public String getFileStatus() {
//         return fileStatus;
//     }
    
//     // 设置文件状态
//     public void setFileStatus(String fileStatus) {
//         this.fileStatus = fileStatus;
        
//         // 更新对应的审核和认领状态
//         if ("已认领".equals(fileStatus)) {
//             this.isVerified = true;
//             this.isClaimed = true;
//         } else if ("审核中".equals(fileStatus)) {
//             this.isVerified = true;
//             this.isClaimed = false;
//         } else {
//             this.isVerified = false;
//             this.isClaimed = false;
//         }
//     }

//     // 检查是否已审核
//     public boolean isVerified() {
//         return isVerified;
//     }

//     // 检查是否已被认领
//     public boolean isClaimed() {
//         return isClaimed;
//     }

//     // 设置审核状态
//     public void setVerified(boolean verified) {
//         isVerified = verified;
//         // 同步更新文件状态
//         if (verified && isClaimed) {
//             fileStatus = "已认领";
//         } else if (verified) {
//             fileStatus = "审核中";
//         } else {
//             fileStatus = "未认领";
//         }
//     }

//     // 设置认领状态
//     public void setClaimed(boolean claimed) {
//         isClaimed = claimed;
//         // 同步更新文件状态
//         if (claimed) {
//             fileStatus = "已认领";
//             isVerified = true; // 认领前必须先审核
//         } else if (isVerified) {
//             fileStatus = "审核中";
//         } else {
//             fileStatus = "未认领";
//         }
//     }

//     // 重写 toString 方法，方便显示失物信息
//     @Override
//     public String toString() {
//         if (date != null && !date.isEmpty() && publisher != null && !publisher.isEmpty()) {
//             return String.format("%s (%s) - 发布者：%s - 状态：%s", 
//                                 itemName, date, publisher, fileStatus);
//         } else {
//             return itemName + " - " + description;
//         }
//     }
    
//     // 新增：转换为文件格式字符串
//     public String toFileString() {
//         return String.format("%s|%s|%s|%s", itemName, date, publisher, fileStatus);
//     }
// }

// // 自定义列表渲染器，用于在每个列表项下方绘制横线
// class CustomListCellRenderer extends DefaultListCellRenderer {
//     @Override
//     public Component getListCellRendererComponent(JList<?> list, Object value, int index, 
//                                                   boolean isSelected, boolean cellHasFocus) {
//         // 调用父类方法进行默认渲染
//         JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, 
//                                                                    isSelected, cellHasFocus);
        
//         // 根据状态设置不同颜色
//         String valueStr = value.toString();
//         if (valueStr.contains("状态：已认领")) {
//             label.setForeground(Color.GREEN.darker());
//         } else if (valueStr.contains("状态：审核中")) {
//             label.setForeground(Color.BLUE);
//         } else if (valueStr.contains("状态：丢失")) {
//             label.setForeground(Color.RED);
//         } else if (valueStr.contains("状态：未认领")) {
//             label.setForeground(Color.BLACK);
//         }
        
//         // 设置字体 - 使用通用中文字体
//         label.setFont(new Font("Dialog", Font.PLAIN, 12));
        
//         // 绘制横线
//         label.setBorder(BorderFactory.createCompoundBorder(
//                 label.getBorder(), // 保留原有边框
//                 BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY) // 在底部添加浅灰色横线
//         ));
        
//         return label;
//     }
// }

// // 失物信息管理类
// class LostItemManager {
//     private static List<LostItem> lostItems = new ArrayList<>();
    
//     // 静态初始化块，程序启动时自动加载数据
//     static {
//         loadLostItemsFromFile();
//     }
    
//     // 从文件加载失物信息 - 使用UTF-8编码读取，修复中文乱码
//     public static void loadLostItemsFromFile() {
//         lostItems.clear(); // 清空现有数据
        
//         File file = new File("lostFound.txt");
//         if (!file.exists()) {
//             // 如果文件不存在，创建空文件
//             try {
//                 file.createNewFile();
//                 System.out.println("创建新的lostFound.txt文件");
//                 // 创建示例数据
//                 lostItems.add(new LostItem("校园卡", "12-10", "张三", "未认领"));
//                 lostItems.add(new LostItem("钥匙串", "12-09", "李四", "已认领"));
//                 saveLostItemsToFile();
//                 return;
//             } catch (IOException e) {
//                 System.err.println("创建文件失败: " + e.getMessage());
//                 JOptionPane.showMessageDialog(null, "创建文件失败：" + e.getMessage(),
//                                           "错误", JOptionPane.ERROR_MESSAGE);
//                 return;
//             }
//         }
        
//         try (BufferedReader reader = new BufferedReader(
//                 new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            
//             String line;
//             int lineCount = 0;
//             while ((line = reader.readLine()) != null) {
//                 lineCount++;
//                 line = line.trim();
                
//                 if (line.isEmpty()) {
//                     continue; // 跳过空行
//                 }
                
//                 // 处理可能的BOM标记
//                 if (line.startsWith("\uFEFF")) {
//                     line = line.substring(1);
//                 }
                
//                 String[] parts = line.split("\\|");
//                 if (parts.length >= 4) { // 确保数据完整性
//                     String name = parts[0].trim();
//                     String date = parts[1].trim();
//                     String publisher = parts[2].trim();
//                     String status = parts[3].trim();
//                     lostItems.add(new LostItem(name, date, publisher, status));
//                 } else {
//                     System.err.println("警告：第" + lineCount + "行数据格式错误，已跳过: " + line);
//                 }
//             }
            
//             System.out.println("成功从文件加载 " + lostItems.size() + " 条失物信息");
            
//         } catch (UnsupportedEncodingException e) {
//             System.err.println("编码错误: " + e.getMessage());
//             JOptionPane.showMessageDialog(null, "编码错误：" + e.getMessage(),
//                                       "错误", JOptionPane.ERROR_MESSAGE);
//         } catch (IOException e) {
//             System.err.println("文件读取失败: " + e.getMessage());
//             JOptionPane.showMessageDialog(null, "加载失物信息失败：" + e.getMessage(),
//                                           "错误", JOptionPane.ERROR_MESSAGE);
//         }
//     }
    
//     // 保存失物信息到文件 - 使用UTF-8编码写入，修复中文乱码
//     public static void saveLostItemsToFile() {
//         try (BufferedWriter writer = new BufferedWriter(
//                 new OutputStreamWriter(new FileOutputStream("lostFound.txt"), StandardCharsets.UTF_8))) {
            
//             for (LostItem item : lostItems) {
//                 writer.write(item.toFileString());
//                 writer.newLine(); // 确保每行数据后换行
//             }
            
//             System.out.println("成功保存 " + lostItems.size() + " 条数据到文件");
            
//         } catch (IOException e) {
//             System.err.println("文件保存失败: " + e.getMessage());
//             JOptionPane.showMessageDialog(null, "保存失败：" + e.getMessage(),
//                                           "错误", JOptionPane.ERROR_MESSAGE);
//         }
//     }
    
//     // 获取所有失物信息
//     public static List<LostItem> getLostItems() {
//         return lostItems;
//     }
    
//     // 添加失物信息（同时保存到文件）
//     public static void addLostItem(LostItem lostItem) {
//         lostItems.add(lostItem);
//         saveLostItemsToFile();
//     }
    
//     // 更新失物状态
//     public static void updateItemStatus(int index, String newStatus) {
//         if (index >= 0 && index < lostItems.size()) {
//             lostItems.get(index).setFileStatus(newStatus);
//             saveLostItemsToFile();
//         }
//     }
    
//     // 重新加载数据
//     public static void reloadData() {
//         loadLostItemsFromFile();
//     }
// }

// // 管理员窗口类
// public class AdminWindow extends JFrame {
//     private JList<String> lostItemList; // 失物列表
//     private JButton verifyButton; // 审核按钮
//     private JButton claimButton; // 标记为已认领按钮
//     private JButton unverifyButton; // 撤销审核按钮
//     private JButton unclaimButton; // 撤销认领按钮
//     private JButton refreshButton; // 刷新按钮
//     private JTextArea displayArea; // 显示操作结果的文本区域
//     private DefaultListModel<String> listModel; // 用于管理列表模型
    
//     // 构造方法，初始化管理员窗口
//     public AdminWindow() {
//         // 设置系统字体，确保中文正常显示
//         setUIFont(new Font("Dialog", Font.PLAIN, 12));
        
//         createUI(); // 创建界面
//         loadInitialData(); // 加载初始数据
//     }
    
//     // 设置UI字体
//     private static void setUIFont(Font font) {
//         java.util.Enumeration<Object> keys = UIManager.getDefaults().keys();
//         while (keys.hasMoreElements()) {
//             Object key = keys.nextElement();
//             Object value = UIManager.get(key);
//             if (value instanceof Font) {
//                 UIManager.put(key, font);
//             }
//         }
//     }
    
//     // 加载初始数据
//     private void loadInitialData() {
//         LostItemManager.loadLostItemsFromFile(); // 从文件加载数据
//         updateLostItemList(); // 更新列表显示
//     }
    
//     // 创建界面的方法
//     private void createUI() {
//         setTitle("校园失物招领系统 - 管理员端"); // 创建窗口
//         setSize(750, 400); // 设置窗口大小
//         setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // 设置关闭行为
//         setLayout(new BorderLayout(5, 5)); // 设置布局为边框布局，组件之间有5像素的间距
        
//         // 创建失物列表
//         listModel = new DefaultListModel<>(); // 创建列表模型
//         lostItemList = new JList<>(listModel); // 创建列表
//         lostItemList.setCellRenderer(new CustomListCellRenderer()); // 设置自定义渲染器
//         lostItemList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // 只能单选
//         JScrollPane listScroller = new JScrollPane(lostItemList); // 创建滚动面板
//         listScroller.setPreferredSize(new Dimension(400, 300)); // 设置列表大小
//         add(listScroller, BorderLayout.WEST); // 将列表添加到窗口的西侧
        
//         // 创建按钮面板
//         JPanel buttonPanel = new JPanel(); // 创建按钮面板
//         buttonPanel.setLayout(new GridLayout(1, 5, 5, 5)); // 网格布局，5个按钮
        
//         // 刷新按钮
//         refreshButton = new JButton("刷新列表");
//         refreshButton.addActionListener(new ActionListener() {
//             @Override
//             public void actionPerformed(ActionEvent e) {
//                 loadInitialData();
//                 displayArea.append("列表已刷新\n");
//             }
//         });
//         buttonPanel.add(refreshButton);
        
//         // 审核按钮
//         verifyButton = new JButton("审核选中的失物");
//         verifyButton.addActionListener(new ActionListener() {
//             @Override
//             public void actionPerformed(ActionEvent e) {
//                 verifySelectedLostItem();
//             }
//         });
//         buttonPanel.add(verifyButton);
        
//         // 标记为已认领按钮
//         claimButton = new JButton("标记为已认领");
//         claimButton.addActionListener(new ActionListener() {
//             @Override
//             public void actionPerformed(ActionEvent e) {
//                 claimSelectedLostItem();
//             }
//         });
//         buttonPanel.add(claimButton);
        
//         // 撤销审核按钮
//         unverifyButton = new JButton("撤销审核");
//         unverifyButton.addActionListener(new ActionListener() {
//             @Override
//             public void actionPerformed(ActionEvent e) {
//                 unverifySelectedLostItem();
//             }
//         });
//         buttonPanel.add(unverifyButton);
        
//         // 撤销认领按钮
//         unclaimButton = new JButton("撤销认领");
//         unclaimButton.addActionListener(new ActionListener() {
//             @Override
//             public void actionPerformed(ActionEvent e) {
//                 unclaimSelectedLostItem();
//             }
//         });
//         buttonPanel.add(unclaimButton);
        
//         add(buttonPanel, BorderLayout.SOUTH); // 将按钮面板添加到窗口的南侧
        
//         // 创建显示区域
//         displayArea = new JTextArea(); // 创建文本区域
//         displayArea.setEditable(false); // 设置文本区域不可编辑
//         displayArea.setFont(new Font("Dialog", Font.PLAIN, 12));
//         JScrollPane displayScroller = new JScrollPane(displayArea); // 创建滚动面板
//         displayScroller.setPreferredSize(new Dimension(300, 300)); // 设置显示区域大小
//         add(displayScroller, BorderLayout.CENTER); // 将显示区域添加到窗口的中部
        
//         // 添加窗口关闭时的保存操作
//         addWindowListener(new java.awt.event.WindowAdapter() {
//             @Override
//             public void windowClosing(java.awt.event.WindowEvent e) {
//                 LostItemManager.saveLostItemsToFile();
//             }
//         });
        
//         setVisible(true); // 显示窗口
//     }
    
//     // 更新失物列表显示的方法
//     private void updateLostItemList() {
//         listModel.clear(); // 清空列表模型
        
//         // 从LostItemManager获取所有失物信息
//         List<LostItem> lostItems = LostItemManager.getLostItems();
//         for (LostItem item : lostItems) {
//             // 将失物信息转换为字符串添加到列表模型
//             listModel.addElement(item.toString());
//         }
        
//         // 显示当前列表数量
//         displayArea.setText(""); // 清空显示区域
//         if (lostItems.size() > 0) {
//             displayArea.append("已加载 " + lostItems.size() + " 条失物信息\n");
//         } else {
//             displayArea.append("未找到失物信息，请检查lostFound.txt文件\n");
//         }
//     }
    
//     // 审核选中的失物的方法
//     private void verifySelectedLostItem() {
//         int selectedIndex = lostItemList.getSelectedIndex(); // 获取选中的失物索引
//         if (selectedIndex != -1) { // 如果有选中的失物
//             List<LostItem> lostItems = LostItemManager.getLostItems(); // 获取所有失物信息
//             LostItem selectedLostItem = lostItems.get(selectedIndex); // 获取选中的失物
//             if (!selectedLostItem.isVerified()) { // 如果失物未审核
//                 int result = JOptionPane.showConfirmDialog(this, // 弹出确认对话框
//                         "确认要审核失物 " + selectedLostItem.getItemName() + " 吗？",
//                         "审核确认",
//                         JOptionPane.YES_NO_OPTION,
//                         JOptionPane.QUESTION_MESSAGE);
//                 if (result == JOptionPane.YES_OPTION) { // 如果用户确认
//                     // 更新状态为"审核中"
//                     LostItemManager.updateItemStatus(selectedIndex, "审核中");
//                     displayArea.append("失物 " + selectedLostItem.getItemName() + " 已审核通过。\n");
//                     updateLostItemList(); // 更新失物列表显示
//                 }
//             } else {
//                 displayArea.append("失物 " + selectedLostItem.getItemName() + " 已经审核过了。\n");
//             }
//         } else {
//             displayArea.append("请先选择一个失物。\n");
//         }
//     }
    
//     // 标记选中的失物为已认领的方法
//     private void claimSelectedLostItem() {
//         int selectedIndex = lostItemList.getSelectedIndex(); // 获取选中的失物索引
//         if (selectedIndex != -1) { // 如果有选中的失物
//             List<LostItem> lostItems = LostItemManager.getLostItems(); // 获取所有失物信息
//             LostItem selectedLostItem = lostItems.get(selectedIndex); // 获取选中的失物
//             if (!selectedLostItem.isClaimed()) { // 如果失物未被认领
//                 int result = JOptionPane.showConfirmDialog(this, // 弹出确认对话框
//                         "确认要标记失物 " + selectedLostItem.getItemName() + " 为已认领吗？",
//                         "标记确认",
//                         JOptionPane.YES_NO_OPTION,
//                         JOptionPane.QUESTION_MESSAGE);
//                 if (result == JOptionPane.YES_OPTION) { // 如果用户确认
//                     // 更新状态为"已认领"
//                     LostItemManager.updateItemStatus(selectedIndex, "已认领");
//                     displayArea.append("失物 " + selectedLostItem.getItemName() + " 已被标记为已认领。\n");
//                     updateLostItemList(); // 更新失物列表显示
//                 }
//             } else {
//                 displayArea.append("失物 " + selectedLostItem.getItemName() + " 已经被标记为已认领。\n");
//             }
//         } else {
//             displayArea.append("请先选择一个失物。\n");
//         }
//     }
    
//     // 撤销审核选中的失物的方法
//     private void unverifySelectedLostItem() {
//         int selectedIndex = lostItemList.getSelectedIndex(); // 获取选中的失物索引
//         if (selectedIndex != -1) { // 如果有选中的失物
//             List<LostItem> lostItems = LostItemManager.getLostItems(); // 获取所有失物信息
//             LostItem selectedLostItem = lostItems.get(selectedIndex); // 获取选中的失物
//             if (selectedLostItem.isVerified()) { // 如果失物已审核
//                 int result = JOptionPane.showConfirmDialog(this, // 弹出确认对话框
//                         "确认要撤销审核失物 " + selectedLostItem.getItemName() + " 吗？",
//                         "撤销审核确认",
//                         JOptionPane.YES_NO_OPTION,
//                         JOptionPane.QUESTION_MESSAGE);
//                 if (result == JOptionPane.YES_OPTION) { // 如果用户确认
//                     // 更新状态为"未认领"
//                     LostItemManager.updateItemStatus(selectedIndex, "未认领");
//                     displayArea.append("失物 " + selectedLostItem.getItemName() + " 的审核状态已撤销。\n");
//                     updateLostItemList(); // 更新失物列表显示
//                 }
//             } else {
//                 displayArea.append("失物 " + selectedLostItem.getItemName() + " 未审核，无法撤销。\n");
//             }
//         } else {
//             displayArea.append("请先选择一个失物。\n");
//         }
//     }
    
//     // 撤销标记选中的失物为已认领的方法
//     private void unclaimSelectedLostItem() {
//         int selectedIndex = lostItemList.getSelectedIndex(); // 获取选中的失物索引
//         if (selectedIndex != -1) { // 如果有选中的失物
//             List<LostItem> lostItems = LostItemManager.getLostItems(); // 获取所有失物信息
//             LostItem selectedLostItem = lostItems.get(selectedIndex); // 获取选中的失物
//             if (selectedLostItem.isClaimed()) { // 如果失物已被认领
//                 int result = JOptionPane.showConfirmDialog(this, // 弹出确认对话框
//                         "确认要撤销标记失物 " + selectedLostItem.getItemName() + " 为已认领吗？",
//                         "撤销标记确认",
//                         JOptionPane.YES_NO_OPTION,
//                         JOptionPane.QUESTION_MESSAGE);
//                 if (result == JOptionPane.YES_OPTION) { // 如果用户确认
//                     // 更新状态为"审核中"
//                     LostItemManager.updateItemStatus(selectedIndex, "审核中");
//                     displayArea.append("失物 " + selectedLostItem.getItemName() + " 的认领状态已撤销。\n");
//                     updateLostItemList(); // 更新失物列表显示
//                 }
//             } else {
//                 displayArea.append("失物 " + selectedLostItem.getItemName() + " 未被认领，无法撤销。\n");
//             }
//         } else {
//             displayArea.append("请先选择一个失物。\n");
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
import java.util.ArrayList;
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

// 管理员窗口类
public class AdminWindow extends JFrame {
    private DefaultTableModel tableModel;
    private List<LostFoundItem> itemList = new ArrayList<>();
    private JTable table;
    private JLabel countLabel;
    
    public AdminWindow() {
        setTitle("校园失物招领系统 - 管理员端");
        setSize(1000, 600);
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
        
        // 第一行：搜索和筛选
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchPanel.setBorder(BorderFactory.createTitledBorder("搜索和筛选"));
        
        searchPanel.add(new JLabel("搜索关键词:"));
        JTextField searchField = new JTextField(20);
        searchPanel.add(searchField);
        
        JButton searchBtn = new JButton("搜索");
        searchBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchItems(searchField.getText());
            }
        });
        searchPanel.add(searchBtn);
        
        searchPanel.add(new JLabel("状态筛选:"));
        JComboBox<String> statusFilter = new JComboBox<>(new String[]{"全部", "未审核", "审核通过", "审核拒绝", "认领待审核", "已认领"});
        searchPanel.add(statusFilter);
        
        JButton filterBtn = new JButton("筛选");
        filterBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                filterByStatus((String) statusFilter.getSelectedItem());
            }
        });
        searchPanel.add(filterBtn);
        
        JButton refreshBtn = new JButton("刷新列表");
        refreshBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadData();
            }
        });
        searchPanel.add(refreshBtn);
        
        // 第二行：操作按钮
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionPanel.setBorder(BorderFactory.createTitledBorder("审核操作"));
        
        JButton approvePublishBtn = new JButton("通过发布审核");
        approvePublishBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                approvePublish();
            }
        });
        actionPanel.add(approvePublishBtn);
        
        JButton rejectPublishBtn = new JButton("拒绝发布审核");
        rejectPublishBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                rejectPublish();
            }
        });
        actionPanel.add(rejectPublishBtn);
        
        JButton approveClaimBtn = new JButton("通过认领审核");
        approveClaimBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                approveClaim();
            }
        });
        actionPanel.add(approveClaimBtn);
        
        JButton rejectClaimBtn = new JButton("拒绝认领审核");
        rejectClaimBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                rejectClaim();
            }
        });
        actionPanel.add(rejectClaimBtn);
        
        JButton deleteBtn = new JButton("删除选中的物品");
        deleteBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteSelectedItem();
            }
        });
        actionPanel.add(deleteBtn);
        
        topPanel.add(searchPanel);
        topPanel.add(actionPanel);
        
        // 中央表格面板
        tableModel = new DefaultTableModel(
                new Object[]{"物品标题", "物品描述", "发布时间", "发布人", "状态"}, 0);
        table = new JTable(tableModel);
        table.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("物品列表"));
        
        // 底部状态栏
        JPanel bottomPanel = new JPanel(new BorderLayout());
        JLabel statusLabel = new JLabel("管理员界面");
        bottomPanel.add(statusLabel, BorderLayout.WEST);
        
        countLabel = new JLabel("总记录数: 0");
        bottomPanel.add(countLabel, BorderLayout.EAST);
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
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
        
        // 更新状态栏
        countLabel.setText("总记录数: " + itemList.size());
    }
    
    // 搜索功能
    private void searchItems(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            loadData();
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
        
        tableModel.setRowCount(0);
        for (LostFoundItem item : results) {
            tableModel.addRow(new Object[]{
                    item.getTitle(),
                    item.getDescription(),
                    item.getTime(),
                    item.getPublisher(),
                    item.getStatus()
            });
        }
        
        countLabel.setText("搜索结果: " + results.size() + " 条");
    }
    
    // 状态筛选
    private void filterByStatus(String status) {
        if ("全部".equals(status)) {
            refreshTable();
            return;
        }
        
        List<LostFoundItem> results = new ArrayList<>();
        for (LostFoundItem item : itemList) {
            if (item.getStatus().equals(status)) {
                results.add(item);
            }
        }
        
        tableModel.setRowCount(0);
        for (LostFoundItem item : results) {
            tableModel.addRow(new Object[]{
                    item.getTitle(),
                    item.getDescription(),
                    item.getTime(),
                    item.getPublisher(),
                    item.getStatus()
            });
        }
        
        countLabel.setText("筛选结果 (" + status + "): " + results.size() + " 条");
    }
    
    // 通过发布审核
    private void approvePublish() {
        int selectedRow = table.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个要审核的物品", 
                                         "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        LostFoundItem selectedItem = itemList.get(selectedRow);
        
        if (!"未审核".equals(selectedItem.getStatus())) {
            JOptionPane.showMessageDialog(this, "只有状态为'未审核'的物品才能进行发布审核", 
                                         "操作失败", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int result = JOptionPane.showConfirmDialog(this, 
                "确认通过物品 '" + selectedItem.getTitle() + "' 的发布审核吗？",
                "确认审核", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        
        if (result == JOptionPane.YES_OPTION) {
            selectedItem.setStatus("审核通过");
            saveData();
            loadData();
            JOptionPane.showMessageDialog(this, "发布审核已通过！", 
                                         "成功", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    // 拒绝发布审核
    private void rejectPublish() {
        int selectedRow = table.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个要审核的物品", 
                                         "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        LostFoundItem selectedItem = itemList.get(selectedRow);
        
        if (!"未审核".equals(selectedItem.getStatus())) {
            JOptionPane.showMessageDialog(this, "只有状态为'未审核'的物品才能进行发布审核", 
                                         "操作失败", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int result = JOptionPane.showConfirmDialog(this, 
                "确认拒绝物品 '" + selectedItem.getTitle() + "' 的发布审核吗？",
                "确认审核", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        
        if (result == JOptionPane.YES_OPTION) {
            selectedItem.setStatus("审核拒绝");
            saveData();
            loadData();
            JOptionPane.showMessageDialog(this, "发布审核已拒绝！", 
                                         "成功", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    // 通过认领审核
    private void approveClaim() {
        int selectedRow = table.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个要审核的物品", 
                                         "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        LostFoundItem selectedItem = itemList.get(selectedRow);
        
        if (!"认领待审核".equals(selectedItem.getStatus())) {
            JOptionPane.showMessageDialog(this, "只有状态为'认领待审核'的物品才能进行认领审核", 
                                         "操作失败", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int result = JOptionPane.showConfirmDialog(this, 
                "确认通过物品 '" + selectedItem.getTitle() + "' 的认领审核吗？",
                "确认审核", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        
        if (result == JOptionPane.YES_OPTION) {
            selectedItem.setStatus("已认领");
            saveData();
            loadData();
            JOptionPane.showMessageDialog(this, "认领审核已通过！", 
                                         "成功", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    // 拒绝认领审核
    private void rejectClaim() {
        int selectedRow = table.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个要审核的物品", 
                                         "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        LostFoundItem selectedItem = itemList.get(selectedRow);
        
        if (!"认领待审核".equals(selectedItem.getStatus())) {
            JOptionPane.showMessageDialog(this, "只有状态为'认领待审核'的物品才能进行认领审核", 
                                         "操作失败", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int result = JOptionPane.showConfirmDialog(this, 
                "确认拒绝物品 '" + selectedItem.getTitle() + "' 的认领审核吗？",
                "确认审核", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        
        if (result == JOptionPane.YES_OPTION) {
            selectedItem.setStatus("审核通过");
            saveData();
            loadData();
            JOptionPane.showMessageDialog(this, "认领审核已拒绝！", 
                                         "成功", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    // 删除选中的物品
    private void deleteSelectedItem() {
        int selectedRow = table.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个要删除的物品", 
                                         "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        LostFoundItem selectedItem = itemList.get(selectedRow);
        
        int result = JOptionPane.showConfirmDialog(this, 
                "确认删除物品 '" + selectedItem.getTitle() + "' 吗？",
                "确认删除", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        
        if (result == JOptionPane.YES_OPTION) {
            itemList.remove(selectedRow);
            saveData();
            loadData();
            JOptionPane.showMessageDialog(this, "物品删除成功！", 
                                         "成功", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    // 保存数据
    private void saveData() {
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
            
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "保存失败：" + e.getMessage(), 
                                         "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
}
