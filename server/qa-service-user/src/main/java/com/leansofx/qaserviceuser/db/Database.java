package com.leansofx.qaserviceuser.db;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

@Component
public class Database {

    private static final String CREATE_DOCTORS = """
            CREATE TABLE IF NOT EXISTS doctors (
              id VARCHAR(64) NOT NULL PRIMARY KEY,
              username VARCHAR(64) NOT NULL UNIQUE,
              password_hash VARCHAR(200) NOT NULL,
              name VARCHAR(100) NOT NULL,
              name_en VARCHAR(100) NOT NULL,
              title VARCHAR(100) NOT NULL,
              title_en VARCHAR(100) NOT NULL,
              department VARCHAR(100) NOT NULL,
              department_en VARCHAR(100) NOT NULL,
              avatar VARCHAR(500) NOT NULL,
              experience VARCHAR(100) NOT NULL,
              experience_en VARCHAR(100) NOT NULL,
              specialties VARCHAR(500) NOT NULL,
              specialties_en VARCHAR(500) NOT NULL,
              is_active TINYINT(1) NOT NULL DEFAULT 0,
              created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
            """;

    private static final String CREATE_PATIENT_USERS = """
            CREATE TABLE IF NOT EXISTS patient_users (
              id VARCHAR(64) NOT NULL PRIMARY KEY,
              username VARCHAR(64) NOT NULL UNIQUE,
              password_hash VARCHAR(200) NOT NULL,
              display_name VARCHAR(100) NOT NULL,
              birthday VARCHAR(20) DEFAULT NULL,
              phone VARCHAR(32) DEFAULT NULL,
              created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
            """;

    private static final String CREATE_AUTH_TOKENS = """
            CREATE TABLE IF NOT EXISTS auth_tokens (
              token VARCHAR(128) NOT NULL PRIMARY KEY,
              user_id VARCHAR(64) NOT NULL,
              username VARCHAR(64) NOT NULL,
              expires_at DATETIME NOT NULL,
              created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              INDEX idx_auth_tokens_user (user_id)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
            """;

    @Value("${qa.data.mode:mysql}")
    private String mode;

    @Value("${qa.datasource.url:jdbc:mysql://localhost:3307/qa_healthcare?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false}")
    private String url;

    @Value("${qa.datasource.username:qa_user}")
    private String username;

    @Value("${qa.datasource.password:qa_pass}")
    private String password;

    public boolean isMemory() {
        return "memory".equalsIgnoreCase(mode);
    }

    public Connection connect() {
        if (isMemory()) {
            throw new IllegalStateException("当前为 memory 数据模式，不应建立数据库连接");
        }
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(url, username, password);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("未找到 MySQL JDBC 驱动", e);
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "无法连接 MySQL，请检查 docker compose 是否已启动以及 qa.datasource 配置：" + e.getMessage(), e);
        }
    }

    @PostConstruct
    public void initialize() {
        if (isMemory()) {
            return;
        }
        try (Connection connection = connect(); Statement statement = connection.createStatement()) {
            statement.executeUpdate(CREATE_DOCTORS);
            statement.executeUpdate(CREATE_PATIENT_USERS);
            statement.executeUpdate(CREATE_AUTH_TOKENS);
        } catch (SQLException e) {
            throw new IllegalStateException("初始化数据库表失败：" + e.getMessage(), e);
        }
    }
}
