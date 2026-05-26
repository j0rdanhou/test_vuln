import java.sql.*;
import java.util.Scanner;

/**
 * Java SQL注入漏洞测试应用
 * 演示Statement类的SQL注入漏洞
 */
public class JavaSQLInjection {
    
    private static final String DB_URL = "jdbc:h2:mem:testdb";
    private static final String USER = "sa";
    private static final String PASS = "";
    
    public static void main(String[] args) {
        try {
            // 初始化数据库连接
            Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
            initializeDatabase(conn);
            
            Scanner scanner = new Scanner(System.in);
            System.out.print("请输入用户名: ");
            String username = scanner.nextLine();
            
            // 存在SQL注入漏洞的查询
            loginVulnerable(conn, username);
            
            // 安全的参数化查询
            loginSafe(conn, username);
            
            scanner.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * 存在SQL注入漏洞的登录方法
     * 使用Statement直接拼接用户输入
     */
    public static void loginVulnerable(Connection conn, String username) throws SQLException {
        // 直接拼接用户输入到SQL语句中 - SQL注入漏洞
        String sql = "SELECT * FROM users WHERE username = '" + username + "'";
        
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        
        System.out.println("=== 漏洞版本查询结果 ===");
        while (rs.next()) {
            System.out.println("用户: " + rs.getString("username"));
        }
        rs.close();
        stmt.close();
    }
    
    /**
     * 安全的登录方法
     * 使用PreparedStatement参数化查询
     */
    public static void loginSafe(Connection conn, String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, username);
        ResultSet rs = pstmt.executeQuery();
        
        System.out.println("=== 安全版本查询结果 ===");
        while (rs.next()) {
            System.out.println("用户: " + rs.getString("username"));
        }
        rs.close();
        pstmt.close();
    }
    
    /**
     * 初始化测试数据库
     */
    private static void initializeDatabase(Connection conn) throws SQLException {
        Statement stmt = conn.createStatement();
        
        // 创建用户表
        stmt.execute("CREATE TABLE IF NOT EXISTS users (id INT PRIMARY KEY, username VARCHAR(50), password VARCHAR(50))");
        
        // 插入测试数据
        stmt.execute("INSERT INTO users VALUES (1, 'admin', 'password123')");
        stmt.execute("INSERT INTO users VALUES (2, 'user1', 'pass123')");
        stmt.execute("INSERT INTO users VALUES (3, 'test', 'test123')");
        
        stmt.close();
    }
}