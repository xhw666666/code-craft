# Workflow SSE 接口测试页面使用说明

## 概述

这个测试页面用于测试 `WorkflowSseController` 的两个接口：
1. **同步执行接口** (`/workflow/execute`) - POST 请求
2. **流式执行接口** (`/workflow/execute-flux`) - GET 请求，支持 Server-Sent Events (SSE)

## 访问方式

启动 Spring Boot 应用后，在浏览器中访问：
```
http://localhost:8080/workflow-test.html
```

## 功能特性

### 1. 统计信息面板
- 总请求数
- 成功请求数
- 失败请求数
- 平均响应时间

### 2. 同步执行测试
- 输入提示词
- 发送 POST 请求到 `/workflow/execute`
- 显示完整的响应结果
- 包含工作流上下文信息

### 3. 流式执行测试 (SSE)
- 输入提示词
- 建立 SSE 连接
- 实时显示工作流执行步骤
- 进度条显示执行进度
- 步骤指示器显示每个步骤的状态
- 支持手动停止执行

### 4. 示例提示词
- HTML页面生成
- Vue项目生成
- Java项目生成
- React项目生成

## 使用方法

### 测试同步接口
1. 在"同步执行工作流测试"区域输入提示词
2. 点击"执行同步工作流"按钮
3. 等待响应完成
4. 查看结果区域显示的完整响应数据

### 测试流式接口
1. 在"流式执行工作流测试"区域输入提示词
2. 点击"开始流式执行"按钮
3. 观察实时执行状态和步骤进度
4. 可以点击"停止执行"按钮中断执行
5. 查看步骤指示器和执行日志

## 技术实现

### 前端技术
- 原生 JavaScript (ES6+)
- CSS3 动画和渐变效果
- Server-Sent Events (SSE) 客户端实现
- 响应式设计

### 后端接口
- **同步接口**: `POST /workflow/execute`
  - 参数: `prompt` (表单参数)
  - 返回: `WorkflowContext` 对象

- **流式接口**: `GET /workflow/execute-flux`
  - 参数: `prompt` (查询参数)
  - 返回: Server-Sent Events 流
  - 事件类型:
    - `workflow_start`: 工作流开始
    - `step_completed`: 步骤完成
    - `workflow_completed`: 工作流完成
    - `workflow_error`: 工作流错误

## 事件格式

SSE 事件采用标准格式：
```
event: event_type
data: {"key": "value"}

```

## 注意事项

1. **浏览器兼容性**: 确保浏览器支持 Server-Sent Events
2. **网络连接**: SSE 连接需要稳定的网络环境
3. **资源清理**: 页面关闭时会自动清理 SSE 连接
4. **错误处理**: 包含完整的错误处理和状态显示

## 故障排除

### 常见问题
1. **SSE 连接失败**: 检查网络连接和后端服务状态
2. **事件不显示**: 检查浏览器控制台是否有错误信息
3. **进度条不更新**: 确认后端正确发送了 `step_completed` 事件

### 调试建议
1. 打开浏览器开发者工具
2. 查看 Network 标签页中的 SSE 连接
3. 检查 Console 标签页中的错误信息
4. 验证后端接口返回的事件格式

## 扩展功能

可以根据需要添加以下功能：
- 历史记录保存
- 批量测试
- 性能分析图表
- 自定义提示词模板
- 结果导出功能
