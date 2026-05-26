package com.test.vulnerability;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import javax.sql.DataSource;

/**
 * Spring Boot主应用类
 * 配置数据源并启动Web应用
 */
@SpringBootApplication
public class SpringBootApp {
    
    public static void main(String[] args) {
        SpringApplication.run(SpringBootApp.class, args);
    }
    
    /**
     * 配置内存H2数据库数据源
     */
    @Bean
    public DataSource dataSource() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.h2.Driver");
        dataSource.setUrl("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE");
        dataSource.setUsername("sa");
        dataSource.setPassword("");
        
        // 初始化数据库表
        initializeDatabase(dataSource);
        
        return dataSource;
    }
    
    /**
     * 初始化测试数据库表结构
     */
    private void initializeDatabase(DataSource dataSource) {
        try (var connection = dataSource.getConnection();
             var stmt = connection.createStatement()) {
            
            // 创建用户表
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id INT PRIMARY KEY,
                    username VARCHAR(50),
                    email VARCHAR(100),
                    password VARCHAR(50)
                )
            """);
            
            // 插入测试数据
            stmt.execute("INSERT INTO users VALUES (1, 'admin', 'admin@test.com', 'password123')");
            stmt.execute("INSERT INTO users VALUES (2, 'user1', 'user1@test.com', 'pass123')");
            stmt.execute("INSERT INTO users VALUES (3, 'test', 'test@test.com', 'test123')");
            
            System.out.println("数据库初始化完成");
            
        } catch (Exception e) {
            System.err.println("数据库初始化失败: " + e.getMessage());
        }
    }
}