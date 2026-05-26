package com.test.vulnerability;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Spring Boot控制器 - 包含SQL注入漏洞
 * 使用Spring框架模拟真实Web应用
 */
@RestController
@RequestMapping("/api/users")
public class UserController {
    
    @Autowired
    private DataSource dataSource;
    
    /**
     * 根据用户名搜索用户 - 存在SQL注入漏洞
     */
    @GetMapping("/search")
    public List<String> searchUsers(@RequestParam("q") String searchTerm) throws SQLException {
        List<String> users = new ArrayList<>();
        
        try (Connection connection = dataSource.getConnection()) {
            // 直接拼接用户输入 - SQL注入漏洞
            String sql = "SELECT username FROM users WHERE username LIKE '%" + searchTerm + "%'";
            
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                users.add(rs.getString("username"));
            }
            
            rs.close();
            stmt.close();
        }
        
        return users;
    }
    
    /**
     * 更新用户邮箱 - 存在SQL注入漏洞
     */
    @PostMapping("/update-email")
    public String updateUserEmail(@RequestParam("username") String username, 
                                 @RequestParam("email") String newEmail) throws SQLException {
        
        try (Connection connection = dataSource.getConnection()) {
            // 直接拼接用户输入 - SQL注入漏洞
            String sql = "UPDATE users SET email = '" + newEmail + "' WHERE username = '" + username + "'";
            
            Statement stmt = connection.createStatement();
            int rowsAffected = stmt.executeUpdate(sql);
            stmt.close();
            
            return rowsAffected > 0 ? "更新成功" : "用户不存在";
        }
    }
    
    /**
     * 删除用户 - 存在SQL注入漏洞
     */
    @DeleteMapping("/delete")
    public String deleteUser(@RequestParam("condition") String condition) throws SQLException {
        
        try (Connection connection = dataSource.getConnection()) {
            // 直接拼接条件 - SQL注入漏洞
            String sql = "DELETE FROM users WHERE " + condition;
            
            Statement stmt = connection.createStatement();
            int result = stmt.executeUpdate(sql);
            stmt.close();
            
            return "删除了 " + result + " 条记录";
        }
    }
    
    /**
     * 安全的搜索方法 - 使用PreparedStatement
     */
    @GetMapping("/search-safe")
    public List<String> searchUsersSafe(@RequestParam("q") String searchTerm) throws SQLException {
        List<String> users = new ArrayList<>();
        
        try (Connection connection = dataSource.getConnection()) {
            String sql = "SELECT username FROM users WHERE username LIKE ?";
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, "%" + searchTerm + "%");
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                users.add(rs.getString("username"));
            }
            
            rs.close();
            pstmt.close();
        }
        
        return users;
    }
    
    /**
     * 批量操作 - 存在SQL注入漏洞
     */
    @PostMapping("/batch-execute")
    public String batchExecute(@RequestBody List<String> sqlStatements) throws SQLException {
        
        try (Connection connection = dataSource.getConnection()) {
            Statement stmt = connection.createStatement();
            
            for (String sql : sqlStatements) {
                // 直接执行用户提供的SQL语句 - 严重SQL注入漏洞
                stmt.addBatch(sql);
            }
            
            int[] results = stmt.executeBatch();
            stmt.close();
            
            return "批量执行完成，影响记录数: " + results.length;
        }
    }
}