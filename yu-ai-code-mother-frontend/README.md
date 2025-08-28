# CodeCraft AI Frontend

这是CodeCraft AI代码生成平台的前端项目，基于Vue 3 + TypeScript + Ant Design Vue构建。

## 功能特性

- 🚀 智能对话：基于SSE流式响应的AI对话功能
- 💬 对话历史：支持查看和管理历史对话
- 🎨 现代化UI：基于Ant Design Vue的美观界面
- 📱 响应式设计：支持桌面端和移动端
- 🔐 用户认证：完整的登录注册系统

## 技术栈

- **框架**: Vue 3 + TypeScript
- **UI组件库**: Ant Design Vue 4.x
- **状态管理**: Pinia
- **路由**: Vue Router 4
- **HTTP客户端**: Axios
- **构建工具**: Vite
- **Markdown渲染**: markdown-it

## 快速开始

### 环境要求

- Node.js >= 16
- npm >= 8

### 安装依赖

```bash
npm install
```

### 环境配置

在项目根目录创建 `.env.local` 文件：

```env
# API 基础地址（后端服务地址）
VITE_API_BASE_URL=http://localhost:8123/api

# 应用部署域名
VITE_DEPLOY_DOMAIN=http://localhost
```

### 启动开发服务器

```bash
npm run dev
```

访问 http://localhost:5173 查看应用。

### 构建生产版本

```bash
npm run build
```

## 项目结构

```
src/
├── api/                 # API接口定义
│   ├── chatController.ts    # 聊天相关接口
│   ├── userController.ts    # 用户相关接口
│   └── ...
├── components/          # 公共组件
│   ├── GlobalHeader.vue     # 全局头部
│   ├── MarkdownRenderer.vue # Markdown渲染器
│   └── ...
├── config/             # 配置文件
│   └── env.ts              # 环境变量配置
├── layouts/            # 布局组件
│   └── BasicLayout.vue      # 基础布局
├── pages/              # 页面组件
│   ├── ChatPage.vue         # 智能对话页面
│   ├── HomePage.vue         # 首页
│   └── ...
├── router/             # 路由配置
│   └── index.ts
├── stores/             # 状态管理
│   └── loginUser.ts         # 用户登录状态
├── utils/              # 工具函数
└── App.vue             # 根组件
```

## 主要功能

### 智能对话

- 支持创建新对话
- 实时流式AI回复
- 对话历史管理
- 自动生成对话标题

### 用户系统

- 用户注册登录
- 用户信息管理
- 权限控制

## API接口

### 聊天相关接口

- `POST /chat/create` - 创建新对话
- `GET /chat/list` - 获取对话列表
- `GET /chat/history` - 获取对话历史
- `POST /chat/delete/{chatId}` - 删除对话
- `POST /chat/send` - 发送消息（SSE流式）

### 用户相关接口

- `POST /user/login` - 用户登录
- `POST /user/register` - 用户注册
- `GET /user/get/login` - 获取当前登录用户

## 开发指南

### 添加新页面

1. 在 `src/pages/` 目录下创建新的Vue组件
2. 在 `src/router/index.ts` 中添加路由配置
3. 在 `src/components/GlobalHeader.vue` 中添加导航链接（如需要）

### 添加新API接口

1. 在 `src/api/` 目录下创建或修改对应的控制器文件
2. 定义TypeScript接口类型
3. 实现API调用函数

### 样式规范

- 使用Ant Design Vue组件库
- 遵循响应式设计原则
- 使用CSS变量和主题色

## 部署

### 开发环境

```bash
npm run dev
```

### 生产环境

```bash
npm run build
npm run preview
```

## 常见问题

### 1. 跨域问题

确保后端服务已正确配置CORS，允许前端域名访问。

### 2. 用户登录状态

前端使用session认证，确保后端session配置正确。

### 3. SSE连接问题

检查网络连接和后端SSE接口是否正常工作。

## 贡献指南

1. Fork 项目
2. 创建功能分支
3. 提交更改
4. 推送到分支
5. 创建 Pull Request

## 许可证

MIT License
