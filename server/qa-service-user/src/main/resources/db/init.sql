-- QA Live Healthcare 初始化脚本
-- 由 docker-compose.yml 挂载到 /docker-entrypoint-initdb.d/01-init.sql
-- 数据库与账号也可由 MySQL 容器的环境变量创建；此处保证手工部署时结构一致。

CREATE DATABASE IF NOT EXISTS qa_healthcare
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS qa_healthcare.doctors (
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS qa_healthcare.patient_users (
  id VARCHAR(64) NOT NULL PRIMARY KEY,
  username VARCHAR(64) NOT NULL UNIQUE,
  password_hash VARCHAR(200) NOT NULL,
  display_name VARCHAR(100) NOT NULL,
  birthday VARCHAR(20) DEFAULT NULL,
  phone VARCHAR(32) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS qa_healthcare.auth_tokens (
  token VARCHAR(128) NOT NULL PRIMARY KEY,
  user_id VARCHAR(64) NOT NULL,
  username VARCHAR(64) NOT NULL,
  expires_at DATETIME NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_auth_tokens_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
