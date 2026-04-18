# 企业知识库问答系统

<p align="center">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen" alt="Spring Boot">
  <img src="https://img.shields.io/badge/Vue-3.4-orange" alt="Vue">
  <img src="https://img.shields.io/badge/MySQL-8.0-blue" alt="MySQL">
  <img src="https://img.shields.io/badge/Redis-7.0-red" alt="Redis">
  <img src="https://img.shields.io/badge/Docker-24.0-blue" alt="Docker">
</p>

> 基于 RAG（检索增强生成）架构的企业文档智能问答系统

## 📖 项目简介

企业知识库问答系统是一个基于 RAG 架构的智能问答平台，支持文档上传、语义检索和 AI 问答功能。系统采用前后端分离架构，后端基于 Spring Boot 构建，前端基于 Vue 3 开发。

## ✨ 功能特性

### 🔐 用户模块
- 用户注册、登录
- JWT Token 认证
- 用户信息管理

### 📄 文档管理
- PDF 文件上传
- 文档列表展示（分页）
- 删除文档
- 全文索引检索

### 💬 AI 问答
- 基于文档内容的智能问答
- 多轮对话（上下文记忆）
- 流式响应（SSE）
- 引用来源展示
- 支持多种 AI 模型（ChatGLM / OpenAI / DeepSeek）

## 🛠 技术栈

### 后端
| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.2.5 | 核心框架 |
| MyBatis-Plus | 3.5.6 | ORM 框架 |
| MySQL | 8.0 | 主数据库 |
| Redis | 7.0 | 缓存 |
| Spring AI | 1.0.0-M6 | AI 集成 |
| JWT | 0.12.5 | 认证 |
| Swagger | 2.3.0 | API 文档 |

### 前端
| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.4 | 框架 |
| Vite | 5.2 | 构建工具 |
| Element Plus | 2.7 | UI 组件 |
| Pinia | 2.1 | 状态管理 |
| Axios | 1.7 | HTTP 客户端 |
| marked | 12.0 | Markdown 渲染 |

## 🚀 快速开始

### 环境要求

- JDK 17+
- Node.js 18+
- MySQL 8.0+
- Redis 7.0+
- Maven 3.9+

### 方式一：Docker 部署（推荐）

```bash
# 克隆项目
git clone <repository-url>
cd enterprise-knowledge-base

# 复制并编辑环境配置
cp .env.example .env
# 编辑 .env 文件，填写真实的配置信息

# 启动所有服务
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f backend

# 停止服务
docker-compose down
```

访问 http://localhost 即可使用。

> **注意**：首次启动前请务必配置 `.env` 文件中的敏感信息！

### 方式二：本地开发

#### 1. 启动 MySQL 和 Redis

使用 Docker 启动：

```bash
docker run -d --name mysql -p 3306:3306 \
  -e MYSQL_ROOT_PASSWORD=root123456 \
  -e MYSQL_DATABASE=knowledge_base \
  mysql:8.0

docker run -d --name redis -p 6379:6379 redis:7-alpine
```

#### 2. 初始化数据库

```bash
# 执行 SQL 脚本
mysql -h localhost -u root -proot123456 knowledge_base < backend/src/main/resources/schema.sql
```

#### 3. 启动后端

```bash
cd backend

# 配置 API Key（可选）
export CHATGLM_API_KEY=your-api-key

# 启动
mvn spring-boot:run
```

后端地址：http://localhost:8080
Swagger UI：http://localhost:8080/swagger-ui.html

#### 4. 启动前端

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端地址：http://localhost:3000

### 配置 AI API Key

编辑 `backend/src/main/resources/application.yml`：

```yaml
ai:
  providers:
    chatglm:
      enabled: true
      api-key: ${CHATGLM_API_KEY:your-chatglm-key}
    openai:
      enabled: true
      api-key: ${OPENAI_API_KEY:your-openai-key}
    deepseek:
      enabled: true
      api-key: ${DEEPSEEK_API_KEY:your-deepseek-key}
```

## 📱 界面预览

### 登录页面
![登录页面](docs/images/login.png)

### 文档管理
![文档管理](docs/images/home.png)

### AI 问答
![AI 问答](docs/images/chat.png)

## 📂 项目结构

```
enterprise-knowledge-base/
├── backend/                    # 后端项目
│   ├── src/main/java/
│   │   └── com/enterprise/knowledge/
│   │       ├── config/         # 配置类
│   │       ├── controller/     # 控制器
│   │       ├── dto/            # 数据传输对象
│   │       ├── entity/         # 实体类
│   │       ├── exception/      # 异常处理
│   │       ├── mapper/         # MyBatis Mapper
│   │       ├── service/        # 服务层
│   │       └── vo/             # 视图对象
│   ├── uploads/                # 上传文件目录
│   └── src/main/resources/
│       ├── mapper/            # Mapper XML
│       ├── application.yml    # 配置文件
│       └── schema.sql         # 数据库脚本
├── frontend/                   # 前端项目
│   ├── src/
│   │   ├── api/               # API 封装
│   │   ├── components/        # 组件
│   │   ├── layouts/           # 布局
│   │   ├── router/           # 路由
│   │   ├── stores/           # 状态管理
│   │   ├── styles/           # 样式
│   │   ├── utils/            # 工具函数
│   │   └── views/            # 页面
│   └── package.json
├── scripts/                    # 部署脚本
│   ├── start.sh              # 启动脚本
│   └── stop.sh               # 停止脚本
├── docker-compose.yml          # Docker 编排
├── .env.example               # 环境变量示例
├── .gitignore                 # Git 忽略文件
├── redis.conf                 # Redis 配置
└── README.md                   # 项目说明
```

## 🔌 API 文档

### 认证接口

| 接口 | 方法 | 描述 |
|------|------|------|
| `/api/auth/register` | POST | 用户注册 |
| `/api/auth/login` | POST | 用户登录 |

### 文档接口

| 接口 | 方法 | 描述 |
|------|------|------|
| `/api/documents/upload` | POST | 上传文档 |
| `/api/documents` | GET | 文档列表 |
| `/api/documents/{id}` | GET | 文档详情 |
| `/api/documents/{id}` | DELETE | 删除文档 |
| `/api/documents/search` | GET | 搜索文档 |

### 问答接口

| 接口 | 方法 | 描述 |
|------|------|------|
| `/api/chat` | POST | 发送消息 |
| `/api/chat/stream` | POST | 流式消息 |
| `/api/chat/conversations` | GET | 会话列表 |
| `/api/chat/conversations/{id}` | GET | 会话详情 |

详细 API 文档请访问 Swagger UI。

## 🔒 安全说明

- 密码使用 BCrypt 加密存储
- JWT Token 认证，有效期 24 小时
- 支持 Token 刷新
- 接口权限控制

## 🧪 测试账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | 123456 | 管理员 |
| test | 123456 | 普通用户 |

## 📝 开发指南

### 添加新功能

1. 在 `entity` 包创建实体类
2. 在 `mapper` 包创建 Mapper 接口
3. 在 `service` 包创建服务接口和实现
4. 在 `controller` 包创建控制器
5. 在前端 `api` 目录添加接口封装

### 代码规范

- 后端：遵循 Java 命名规范
- 前端：遵循 Vue 3 组件规范
- 提交信息：使用中文描述

## 🐛 常见问题

### 1. 文件上传失败
- 检查文件格式（仅支持 PDF）
- 检查文件大小（不超过 50MB）
- 检查存储目录权限

### 2. AI 问答无响应
- 检查 API Key 配置
- 检查网络连接
- 查看后端日志

### 3. 数据库连接失败
- 检查 MySQL 服务状态
- 检查数据库配置
- 验证用户名密码

## 📄 许可证

本项目基于 Apache License 2.0 许可证。

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

## 📧 联系方式

- 邮箱：support@enterprise.com
- 官网：www.enterprise.com
