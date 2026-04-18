-- ============================================
-- 企业知识库问答系统 - 数据库建表脚本
-- 数据库: knowledge_base
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS knowledge_base 
    DEFAULT CHARACTER SET utf8mb4 
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE knowledge_base;

-- ============================================
-- 用户表
-- ============================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码（加密）',
    nickname VARCHAR(100) DEFAULT NULL COMMENT '昵称',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    avatar VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0-未删除，1-已删除',
    INDEX idx_username (username),
    INDEX idx_status (status),
    INDEX idx_deleted (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ============================================
-- 文档表
-- ============================================
DROP TABLE IF EXISTS kb_document;
CREATE TABLE kb_document (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '文档ID',
    title VARCHAR(255) NOT NULL COMMENT '文档标题',
    file_name VARCHAR(255) NOT NULL COMMENT '文件名',
    file_path VARCHAR(500) NOT NULL COMMENT '文件路径',
    file_size BIGINT DEFAULT 0 COMMENT '文件大小（字节）',
    file_type VARCHAR(100) DEFAULT 'application/pdf' COMMENT '文件类型',
    content LONGTEXT COMMENT '文档内容（提取的文本）',
    summary TEXT COMMENT '文档摘要',
    user_id BIGINT NOT NULL COMMENT '上传用户ID',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '处理状态：0-处理中，1-已完成，2-失败',
    category VARCHAR(100) DEFAULT NULL COMMENT '文档分类',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0-未删除，1-已删除',
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_deleted (deleted),
    INDEX idx_create_time (create_time),
    FULLTEXT INDEX ft_content (content, title, summary) -- 全文索引
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文档表';

-- ============================================
-- 对话会话表
-- ============================================
DROP TABLE IF EXISTS kb_conversation;
CREATE TABLE kb_conversation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '会话ID',
    title VARCHAR(255) DEFAULT NULL COMMENT '会话标题',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0-未删除，1-已删除',
    INDEX idx_user_id (user_id),
    INDEX idx_deleted (deleted),
    INDEX idx_update_time (update_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='对话会话表';

-- ============================================
-- 消息表
-- ============================================
DROP TABLE IF EXISTS kb_message;
CREATE TABLE kb_message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
    conversation_id BIGINT NOT NULL COMMENT '会话ID',
    role VARCHAR(20) NOT NULL COMMENT '角色：user-用户，assistant-AI助手',
    content TEXT NOT NULL COMMENT '消息内容',
    ref_ids VARCHAR(500) DEFAULT NULL COMMENT '引用的文档ID（多个用逗号分隔）',
    reference_content TEXT DEFAULT NULL COMMENT '引用内容（JSON格式）',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0-未删除，1-已删除',
    INDEX idx_conversation_id (conversation_id),
    INDEX idx_role (role),
    INDEX idx_deleted (deleted),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息表';

-- ============================================
-- 初始化测试数据
-- ============================================

-- 插入测试用户（密码是 123456 的 BCrypt 加密）
INSERT INTO sys_user (username, password, nickname, email, status) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '管理员', 'admin@example.com', 1),
('test', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '测试用户', 'test@example.com', 1);

-- 插入测试文档
INSERT INTO kb_document (title, file_name, file_path, file_size, file_type, content, summary, user_id, status) VALUES
('企业知识库使用指南', 'knowledge_guide.pdf', '/uploads/2024/01/knowledge_guide.pdf', 1024000, 'application/pdf', 
'企业知识库使用指南

一、系统概述
企业知识库是一个集中管理企业文档和知识的平台，支持文档上传、检索和智能问答功能。

二、主要功能
1. 文档管理：支持上传、查看、删除文档
2. 智能问答：基于文档内容进行AI问答
3. 全文检索：快速搜索文档内容
4. 多轮对话：支持上下文记忆的连续对话

三、使用流程
1. 注册登录系统
2. 上传PDF文档
3. 在问答模块提问
4. 查看AI回答和引用来源

四、注意事项
- 仅支持PDF格式文件
- 文件大小不超过50MB
- 请确保文档内容清晰可读', 
'企业知识库使用指南，包含系统概述、主要功能、使用流程和注意事项...', 1, 1),

('技术架构说明', 'architecture.pdf', '/uploads/2024/01/architecture.pdf', 2048000, 'application/pdf',
'技术架构说明文档

一、系统架构
本系统采用前后端分离架构，后端使用Spring Boot，前端使用Vue 3。

二、技术栈

后端技术：
- Spring Boot 3.2：核心框架
- MyBatis-Plus：ORM框架
- MySQL 8.0：主数据库
- Redis：缓存和会话管理
- Spring AI：AI模型集成
- JWT：用户认证

前端技术：
- Vue 3：渐进式JavaScript框架
- Vite：新一代前端构建工具
- Element Plus：UI组件库
- Pinia：状态管理
- Axios：HTTP请求库

三、部署架构
系统支持Docker容器化部署，使用Docker Compose编排服务。

四、安全策略
1. JWT Token认证
2. 密码BCrypt加密存储
3. 接口权限控制
4. SQL注入防护',
'技术架构说明文档，涵盖系统架构、技术栈、部署架构和安全策略...', 1, 1);
