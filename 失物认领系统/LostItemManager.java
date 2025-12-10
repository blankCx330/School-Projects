// 

import javax.swing.*;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class LostItemManager {
    private static List<LostItem> lostItems = new ArrayList<>();
    
    // 静态初始化块，在类加载时自动从文件加载数据
    static {
        loadLostItemsFromFile();
    }
    
    // 添加失物信息，并自动保存到文件
    public static void addLostItem(LostItem lostItem) {
        lostItems.add(lostItem);
        saveLostItemsToFile();
    }
    
    // 获取所有失物信息
    public static List<LostItem> getLostItems() {
        return lostItems;
    }
    
    // 更新失物状态
    public static void updateItemStatus(int index, String newStatus) {
        if (index >= 0 && index < lostItems.size()) {
            lostItems.get(index).setFileStatus(newStatus);
            saveLostItemsToFile();
        }
    }
    
    // 从文件加载失物信息
    public static void loadLostItemsFromFile() {
        lostItems.clear(); // 清空现有数据
        
        try (BufferedReader reader = new BufferedReader(new FileReader("lostFound.txt"))) {
            String line;
            int lineNumber = 0;
            
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                
                // 跳过空行
                if (line.isEmpty()) {
                    continue;
                }
                
                // 使用"\\|"正则表达式分割竖线字符
                String[] parts = line.split("\\|");
                
                if (parts.length >= 4) { // 确保数据完整性
                    String name = parts[0].trim();
                    String date = parts[1].trim();
                    String publisher = parts[2].trim();
                    String status = parts[3].trim();
                    
                    // 使用文件格式的构造方法创建LostItem对象
                    lostItems.add(new LostItem(name, date, publisher, status));
                } else {
                    System.err.println("警告：第" + lineNumber + "行数据格式错误，已跳过: " + line);
                }
            }
            
            System.out.println("成功从文件加载 " + lostItems.size() + " 条失物信息");
            
        } catch (IOException e) {
            System.err.println("文件读取失败: " + e.getMessage());
            
            // 如果文件不存在，创建默认测试数据
            if (lostItems.isEmpty()) {
                System.out.println("创建默认测试数据...");
                lostItems.add(new LostItem("Ak(久经沙场)", "12-10", "小美", "丢失"));
                lostItems.add(new LostItem("M4(久经沙场)", "12-10", "小美", "未认领"));
                saveLostItemsToFile();
            }
        }
    }
    
    // 保存失物信息到文件
    public static void saveLostItemsToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("lostFound.txt"))) {
            for (LostItem item : lostItems) {
                // 使用LostItem的toFileString()方法获取文件格式字符串
                writer.write(item.toFileString());
                writer.newLine(); // 确保每行数据后换行
            }
            
            System.out.println("成功保存 " + lostItems.size() + " 条数据到文件");
            
        } catch (IOException e) {
            System.err.println("文件保存失败: " + e.getMessage());
            JOptionPane.showMessageDialog(null, "保存失败：" + e.getMessage(),
                                          "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // 重新加载数据（用于手动刷新）
    public static void reloadData() {
        loadLostItemsFromFile();
    }
}