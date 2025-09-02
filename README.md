
<div align="center">

<img src="code-craft-frontend/public/logo.png" alt="CodeCraft AI Logo" width="160" style="margin-top: 24px;" />

<h1>CodeCraft AI - AI驱动的代码生成与网站部署平台</h1>

![CodeCraft AI Logo](https://img.shields.io/badge/CodeCraft-AI-blue?style=for-the-badge&logo=code)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.4-green?style=for-the-badge&logo=spring-boot)
![Vue.js](https://img.shields.io/badge/Vue.js-3.5.17-green?style=for-the-badge&logo=vue.js)
![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=java)
![TypeScript](https://img.shields.io/badge/TypeScript-5.8-blue?style=for-the-badge&logo=typescript)

**AI-powered code generation and website deployment platform**

[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Build Status](https://img.shields.io/badge/Build-Passing-brightgreen)](https://github.com/your-repo/codecraft-ai)
[![Version](https://img.shields.io/badge/Version-0.0.1--SNAPSHOT-blue)](https://github.com/your-repo/codecraft-ai/releases)

</div>

## 📖 项目简介

CodeCraft AI 是一个基于人工智能的代码生成与网站部署平台，集成了 LangChain4j、LangGraph4j 等先进的 AI 技术栈，为用户提供智能化的代码生成、项目构建和部署服务。

### 🎯 核心特性

- 🤖 **AI 代码生成**: 基于 LangChain4j 和 LangGraph4j 的智能代码生成
- 🎨 **可视化界面**: 现代化的 Vue.js 3 + TypeScript 前端界面
- 🔄 **工作流引擎**: 基于 LangGraph4j 的可视化工作流编排
- 📱 **实时对话**: 支持 SSE 流式响应的智能对话系统
- 🚀 **一键部署**: 自动化的项目构建和部署流程
- 📊 **项目管理**: 完整的应用生命周期管理
- 🔐 **用户系统**: 基于 Session + Redis 的用户认证系统
- 📈 **监控统计**: 完整的操作日志和统计分析

## 🏗️ 技术架构

### 后端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| **Spring Boot** | 3.5.4 | 主框架 |
| **Java** | 21 | 开发语言 |
| **LangChain4j** | 1.2.0 | AI 应用框架 |
| **LangGraph4j** | 1.6.0-rc2 | 工作流引擎 |
| **MyBatis-Flex** | 1.11.0 | ORM 框架 |
| **MySQL** | 8.0+ | 数据库 |
| **Redis** | 6.0+ | 缓存和会话存储 |
| **Redisson** | 3.50.0 | 分布式锁 |
| **Knife4j** | 4.4.0 | API 文档 |
| **Selenium** | 4.33.0 | 网页截图 |
| **腾讯云 COS** | 5.6.227 | 对象存储 |

### 前端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| **Vue.js** | 3.5.17 | 前端框架 |
| **TypeScript** | 5.8.0 | 开发语言 |
| **Vite** | 7.0.0 | 构建工具 |
| **Ant Design Vue** | 4.2.6 | UI 组件库 |
| **Pinia** | 3.0.3 | 状态管理 |
| **Vue Router** | 4.5.1 | 路由管理 |
| **Axios** | 1.11.0 | HTTP 客户端 |
| **Markdown-it** | 14.1.0 | Markdown 渲染 |
| **Shiki** | 3.12.0 | 代码高亮 |

## 🚀 快速开始

### 环境要求

- **Java**: 21+
- **Node.js**: 18+
- **MySQL**: 8.0+
- **Redis**: 6.0+
- **Maven**: 3.8+

### 后端部署

1. **克隆项目**
```bash
git clone https://github.com/your-repo/codecraft-ai.git
cd codecraft-ai
```

2. **配置数据库**
```sql
-- 创建数据库
CREATE DATABASE codecraft_ai CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

3. **配置应用**
编辑 `src/main/resources/application.yml`，设置数据库、Redis、端口等（示例见下方“配置说明”）。

4. **启动应用**
```bash
# 编译项目
mvn clean compile

# 启动应用
mvn spring-boot:run
```

### 前端部署

1. **进入前端目录**
```bash
cd code-craft-frontend
```

2. **配置环境变量**
在项目根目录创建 `.env.local`（或 `.env.development`），示例：
```bash
VITE_DEPLOY_DOMAIN=http://localhost
VITE_API_BASE_URL=http://localhost:8123/api
```

3. **安装依赖**
```bash
npm install
```

4. **启动开发服务器**
```bash
npm run dev
```

5. **构建生产版本**
```bash
npm run build
```

## 📚 文档

### API 文档

启动应用后，访问以下地址查看 API 文档：

- **Knife4j 文档**: http://localhost:8123/doc.html
- **OpenAPI JSON**: http://localhost:8123/v3/api-docs
- **OpenAPI YAML**: http://localhost:8123/v3/api-docs.yaml

### 架构文档

- **详细架构文档**: 暂未提供（将包含完整的系统架构设计、技术选型、部署方案等）

### 主要接口

#### 用户管理
- `POST /api/user/register` - 用户注册
- `POST /api/user/login` - 用户登录
- `POST /api/user/logout` - 用户登出
- `GET /api/user/get/login` - 获取当前用户

#### 应用管理
- `POST /api/app/add` - 创建应用
- `GET /api/app/get` - 获取应用详情
- `POST /api/app/list/page/vo` - 分页查询应用
- `POST /api/app/update` - 更新应用
- `POST /api/app/delete` - 删除应用

#### 对话系统
- `POST /api/chat/create` - 创建对话
- `POST /api/chat/send` - 发送消息 (SSE)
- `GET /api/chat/list` - 获取对话列表
- `POST /api/chat/delete/{chatId}` - 删除对话

#### 工作流
- `POST /api/workflow/execute` - 同步执行工作流
- `GET /api/workflow/execute-flux` - 流式执行工作流
- `GET /api/workflow/test-connection` - 测试连接

## 🔧 配置说明

### 应用配置

```yaml
spring:
  application:
    name: codecraft-ai
  profiles:
    active: local
  datasource:
    url: jdbc:mysql://localhost:3306/codecraft_ai
    username: your_username
    password: your_password
  redis:
    host: localhost
    port: 6379
    password: your_redis_password

server:
  port: 8123
  servlet:
    context-path: /

# AI 服务配置
ai:
  openai:
    api-key: your_openai_api_key
    base-url: https://api.openai.com/v1
  dashscope:
    api-key: your_dashscope_api_key
```

### 前端配置

```typescript
// src/config/env.ts
export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8123/api'
export const DEPLOY_DOMAIN = import.meta.env.VITE_DEPLOY_DOMAIN || 'http://localhost'
```

## 🏗️ 系统架构

### 整体架构图

```mermaid
graph TB
    subgraph "前端层 (Frontend Layer)"
        A[Vue.js 3 + TypeScript]
        B[Ant Design Vue]
        C[Pinia 状态管理]
        D[Vue Router]
    end

    subgraph "网关层 (Gateway Layer)"
        E[Spring Boot Web]
        F[负载均衡]
        G[API 限流]
    end

    subgraph "应用层 (Application Layer)"
        H[用户服务]
        I[应用管理服务]
        J[对话服务]
        K[工作流服务]
        L[代码生成服务]
    end

    subgraph "AI 服务层 (AI Service Layer)"
        M[LangChain4j]
        N[LangGraph4j]
        O[OpenAI API]
        P[DashScope API]
    end

    subgraph "数据层 (Data Layer)"
        Q[(MySQL)]
        R[(Redis)]
        S[腾讯云 COS]
    end

    subgraph "基础设施层 (Infrastructure Layer)"
        T[监控告警]
        U[日志收集]
        V[配置管理]
    end

    A --> E
    B --> E
    C --> E
    D --> E
    
    E --> H
    E --> I
    E --> J
    E --> K
    E --> L
    
    H --> M
    I --> M
    J --> M
    K --> N
    L --> O
    L --> P
    
    H --> Q
    I --> Q
    J --> Q
    K --> Q
    L --> Q
    
    H --> R
    I --> R
    J --> R
    K --> R
    L --> R
    
    L --> S
    
    H --> T
    I --> T
    J --> T
    K --> T
    L --> T
```

### 技术架构图

#### 后端技术架构

```mermaid
graph LR
    subgraph "Web 层"
        A[Spring Boot Web]
        B[Spring Security]
        C[Knife4j API 文档]
    end

    subgraph "业务层"
        D[Spring AOP]
        E[业务服务]
        F[工作流引擎]
    end

    subgraph "AI 集成层"
        G[LangChain4j]
        H[LangGraph4j]
        I[AI 服务工厂]
    end

    subgraph "数据访问层"
        J[MyBatis-Flex]
        K[Redis Template]
        L[Redisson]
    end

    subgraph "存储层"
        M[MySQL]
        N[Redis]
        O[腾讯云 COS]
    end

    A --> D
    B --> D
    C --> D
    
    D --> E
    D --> F
    
    E --> G
    F --> H
    G --> I
    H --> I
    
    E --> J
    E --> K
    E --> L
    
    J --> M
    K --> N
    L --> N
    E --> O
```

#### 前端技术架构

```mermaid
graph TB
    subgraph "表现层"
        A[Vue.js 3]
        B[TypeScript]
        C[Ant Design Vue]
    end

    subgraph "状态管理"
        D[Pinia Store]
        E[Vue Router]
    end

    subgraph "网络层"
        F[Axios]
        G[WebSocket]
        H[SSE]
    end

    subgraph "工具层"
        I[Markdown-it]
        J[Shiki]
        K[Date-fns]
    end

    subgraph "构建工具"
        L[Vite]
        M[ESLint]
        N[Prettier]
    end

    A --> D
    B --> D
    C --> D
    
    D --> E
    
    A --> F
    A --> G
    A --> H
    
    A --> I
    A --> J
    A --> K
    
    L --> M
    L --> N
```

### 数据流图

#### 用户请求处理流程

```mermaid
sequenceDiagram
    participant U as 用户
    participant F as 前端
    participant G as 网关
    participant S as 服务
    participant AI as AI服务
    participant DB as 数据库
    participant Cache as 缓存

    U->>F: 发送请求
    F->>G: API调用
    G->>G: 认证授权
    G->>G: 限流检查
    G->>S: 路由到服务
    S->>Cache: 查询缓存
    alt 缓存命中
        Cache-->>S: 返回缓存数据
    else 缓存未命中
        S->>DB: 查询数据库
        DB-->>S: 返回数据
        S->>Cache: 更新缓存
    end
    alt AI处理
        S->>AI: 调用AI服务
        AI-->>S: 返回AI结果
    end
    S-->>G: 返回响应
    G-->>F: 返回数据
    F-->>U: 展示结果
```

#### 代码生成工作流

```mermaid
graph TD
    A[用户输入需求] --> B[需求分析]
    B --> C[工作流编排]
    C --> D[代码生成]
    D --> E[代码优化]
    E --> F[质量检查]
    F --> G{检查通过?}
    G -->|是| H[生成项目]
    G -->|否| I[重新生成]
    I --> D
    H --> J[部署测试]
    J --> K[返回结果]
```

### 部署架构

#### 生产环境部署

```mermaid
graph TB
    subgraph "负载均衡层"
        A[Nginx]
        B[CDN]
    end

    subgraph "应用服务器"
        C[Spring Boot 应用 1]
        D[Spring Boot 应用 2]
        E[Spring Boot 应用 N]
    end

    subgraph "数据库层"
        F[MySQL 主库]
        G[MySQL 从库]
        H[Redis 集群]
    end

    subgraph "存储层"
        I[腾讯云 COS]
        J[文件存储]
    end

    subgraph "监控层"
        K[Prometheus]
        L[Grafana]
        M[ELK Stack]
    end

    A --> C
    A --> D
    A --> E
    B --> A
    
    C --> F
    D --> F
    E --> F
    
    C --> G
    D --> G
    E --> G
    
    C --> H
    D --> H
    E --> H
    
    C --> I
    D --> I
    E --> I
    
    C --> K
    D --> K
    E --> K
    
    K --> L
    K --> M
```

## 🏛️ 项目结构

```
codecraft-ai/
├── src/                          # 后端源码
│   ├── main/
│   │   ├── java/com/xue/aicode/
│   │   │   ├── controller/       # 控制器层
│   │   │   ├── service/          # 服务层
│   │   │   ├── entity/           # 实体类
│   │   │   ├── mapper/           # 数据访问层
│   │   │   ├── config/           # 配置类
│   │   │   ├── langgraph4j/      # 工作流引擎
│   │   │   └── utils/            # 工具类
│   │   └── resources/
│   │       ├── application.yml   # 主配置文件
│   │       └── banner.txt        # 启动横幅
│   └── test/                     # 测试代码
├── code-craft-frontend/          # 前端项目
│   ├── src/
│   │   ├── components/           # Vue 组件
│   │   ├── pages/                # 页面视图
│   │   ├── api/                  # API 接口
│   │   ├── stores/               # 状态管理
│   │   ├── router/               # 路由
│   │   ├── layouts/              # 布局
│   │   ├── assets/               # 静态资源
│   │   ├── config/               # 配置
│   │   └── utils/                # 工具函数
│   ├── package.json
│   └── vite.config.ts
├── pom.xml                       # Maven 配置
├── package.json                  # Node.js 配置
└── README.md                     # 项目文档
```

## 🎨 功能特性

### AI 代码生成
- 基于自然语言描述的代码生成
- 支持多种编程语言和框架
- 智能代码补全和优化建议
- 代码质量检查和重构建议

### 工作流引擎
- 可视化工作流设计器
- 支持条件分支和循环
- 实时工作流执行监控
- 工作流版本管理

### 项目管理
- 应用生命周期管理
- 版本控制和回滚
- 团队协作和权限管理
- 项目模板和快速创建

### 智能对话
- 基于 SSE 的实时对话
- 上下文记忆和会话管理
- 多轮对话和意图识别
- 对话历史记录和搜索

## 🔐 安全特性

- **用户认证**: 基于 Session + Redis 的认证系统
- **权限控制**: 基于角色的访问控制 (RBAC)
- **API 限流**: 基于 Redis 的分布式限流
- **数据加密**: 敏感数据加密存储
- **操作审计**: 完整的操作日志记录

## 📊 监控和日志

- **应用监控**: Spring Boot Actuator
- **日志管理**: 结构化日志输出
- **性能监控**: 接口响应时间统计
- **错误追踪**: 异常堆栈信息记录

## 🤝 贡献指南

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开 Pull Request

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## 📞 联系我们

- **项目主页**: [https://github.com/your-repo/codecraft-ai](https://github.com/your-repo/codecraft-ai)
- **问题反馈**: [Issues](https://github.com/your-repo/codecraft-ai/issues)
- **邮箱**: your-email@example.com

## 🙏 致谢

感谢以下开源项目的支持：

- [Spring Boot](https://spring.io/projects/spring-boot)
- [Vue.js](https://vuejs.org/)
- [LangChain4j](https://github.com/langchain4j/langchain4j)
- [LangGraph4j](https://github.com/langchain4j/langgraph4j)
- [Ant Design Vue](https://antdv.com/)

---

<div align="center">

**代码即诗，运行即美** ✨

Made with ❤️ by CodeCraft AI Team

</div>
