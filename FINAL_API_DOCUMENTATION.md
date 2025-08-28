# 智能对话功能 API 接口文档（最终版）

## 概述

本文档描述了智能对话功能所需的后端API接口。所有接口都遵循RESTful设计原则，返回JSON格式数据。

**重要说明：** 智能对话功能通过 `type` 参数来区分不同类型的聊天记录：
- `type = 0`：网站生成历史
- `type = 1`：智能对话历史

## 基础响应格式

所有API接口都使用统一的响应格式：

```json
{
  "code": 0,
  "data": {},
  "message": "操作成功"
}
```

错误响应格式：

```json
{
  "code": -1,
  "message": "错误信息"
}
```

## 接口列表

### 1. 创建智能对话

**接口地址：** `POST /chat/create`

**请求头：**
```
Content-Type: application/json
Authorization: Bearer YOUR_TOKEN
```

**请求参数：**
```json
{
  "title": "新对话",
  "userId": 123,
  "type": 1
}
```

**响应数据：**
```json
{
  "code": 0,
  "data": {
    "id": "chat_123456",
    "title": "新对话",
    "createTime": 1703123456789,
    "updateTime": 1703123456789
  },
  "message": "创建成功"
}
```

**字段说明：**
- `title`: 对话标题（必填）
- `userId`: 用户ID（必填）
- `type`: 类型标识，固定为1（必填）
- `id`: 对话唯一标识（返回）
- `createTime`: 创建时间戳（返回）
- `updateTime`: 更新时间戳（返回）

### 2. 获取智能对话历史

**接口地址：** `GET /appChatHistory/ai`

**请求头：**
```
Authorization: Bearer YOUR_TOKEN
```

**请求参数：**
```
?userId=123&type=1&pageSize=50&pageNumber=1
```

**响应数据：**
```json
{
  "code": 0,
  "data": {
    "records": [
      {
        "id": 123456,
        "message": "关于Python的问题",
        "messageType": "user",
        "userId": 123,
        "type": 1,
        "createTime": "2023-12-21T10:30:00",
        "updateTime": "2023-12-21T10:30:00"
      }
    ],
    "pageNumber": 1,
    "pageSize": 50,
    "totalPage": 1,
    "totalRow": 1
  },
  "message": "获取成功"
}
```

**字段说明：**
- `userId`: 用户ID（必填）
- `type`: 类型标识，固定为1（必填）
- `pageSize`: 每页数量，默认10（可选）
- `pageNumber`: 页码，默认1（可选）
- `id`: 聊天记录唯一标识（返回）
- `message`: 消息内容（返回）
- `messageType`: 消息类型，user/ai（返回）
- `createTime`: 创建时间（返回）
- `updateTime`: 更新时间（返回）

### 3. 保存智能对话消息（可选）

**接口地址：** `POST /appChatHistory/add`

**请求头：**
```
Content-Type: application/json
Authorization: Bearer YOUR_TOKEN
```

**请求参数：**
```json
{
  "message": "帮我写一个Python函数",
  "messageType": "user",
  "userId": 123,
  "type": 1,
  "chatId": "chat_123456"
}
```

**响应数据：**
```json
{
  "code": 0,
  "data": 123456,
  "message": "保存成功"
}
```

**字段说明：**
- `message`: 消息内容（必填）
- `messageType`: 消息类型，user/ai（必填）
- `userId`: 用户ID（必填）
- `type`: 类型标识，固定为1（必填）
- `chatId`: 对话ID（可选）

**说明：** 此接口为可选接口，因为AI对话接口已经包含了自动保存功能。

### 4. 删除智能对话历史

**接口地址：** `DELETE /appChatHistory/ai`

**请求头：**
```
Authorization: Bearer YOUR_TOKEN
```

**请求参数：**
```
?userId=123&type=1
```

**响应数据：**
```json
{
  "code": 0,
  "data": true,
  "message": "删除成功"
}
```

**字段说明：**
- `userId`: 用户ID（必填）
- `type`: 类型标识，固定为1（必填）

### 5. 调用AI接口（核心接口）

**接口地址：** `POST /chat/ai`

**请求头：**
```
Content-Type: application/json
Authorization: Bearer YOUR_TOKEN
```

**请求参数：**
```json
{
  "chatId": "chat_123456",
  "message": "帮我写一个Python函数",
  "history": [
    {
      "id": "msg_001",
      "type": "user",
      "content": "你好，请介绍一下你自己",
      "timestamp": 1703123456789
    },
    {
      "id": "msg_002",
      "type": "ai",
      "content": "你好！我是您的AI助手...",
      "timestamp": 1703123456790
    }
  ]
}
```

**响应数据：**
```json
{
  "code": 0,
  "data": {
    "content": "好的，这里是一个简单的Python函数示例：\n\n```python\ndef greet(name):\n    return f\"Hello, {name}!\"\n```",
    "usage": {
      "prompt_tokens": 150,
      "completion_tokens": 80,
      "total_tokens": 230
    }
  },
  "message": "AI回复成功"
}
```

**字段说明：**
- `chatId`: 对话ID（必填）
- `message`: 用户当前消息（必填，会自动保存到数据库）
- `history`: 历史消息列表（可选，用于上下文）
  - `id`: 消息ID
  - `type`: 消息类型，user/ai
  - `content`: 消息内容
  - `timestamp`: 时间戳
- `content`: AI回复内容（返回，会自动保存到数据库）
- `usage`: 令牌使用情况（返回，可选）

**重要说明：** 此接口不仅调用AI服务获取回复，还会自动保存用户消息和AI回复到数据库。前端不需要单独调用保存消息接口。

## 数据库设计

### 需要两个表：

1. **对话表 (chat)** - 存储对话基本信息
```sql
CREATE TABLE chat (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(255) NOT NULL,
  user_id BIGINT NOT NULL,
  type INT DEFAULT 1, -- 1表示智能对话
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_user_type (user_id, type)
);
```

2. **聊天历史表 (chat_history)** - 复用现有表，添加type字段
```sql
-- 在现有的chat_history表中添加type字段
ALTER TABLE chat_history ADD COLUMN type INT DEFAULT 0;

-- 创建索引
CREATE INDEX idx_chat_history_type ON chat_history(type);
CREATE INDEX idx_chat_history_user_type ON chat_history(user_id, type);
```

## 接口流程说明

### 点击"新建对话"的流程：
1. 调用创建对话接口：`POST /chat/create`
2. 获取后端返回的对话ID
3. 刷新历史列表：调用 `GET /appChatHistory/ai`
4. 显示空对话界面

### 发送消息的流程：
1. 调用AI接口：`POST /chat/ai`（自动保存用户消息和AI回复）

### 加载历史对话的流程：
1. 调用 `GET /appChatHistory/ai` 获取所有消息
2. 前端按时间排序和分组
3. 显示对话列表

## 后端实现建议

### AI接口实现要点：
1. **接收用户消息**：从请求中获取用户消息
2. **调用AI服务**：调用第三方AI服务（如OpenAI、Claude等）
3. **自动保存**：
   - 保存用户消息到数据库
   - 保存AI回复到数据库
   - 更新对话的更新时间
4. **返回结果**：返回AI回复内容

### 示例实现逻辑（Java）：
```java
@PostMapping("/chat/ai")
public BaseResponse<AIResponse> callAI(@RequestBody CallAIRequest request) {
    try {
        // 1. 保存用户消息
        saveMessage(request.getChatId(), request.getMessage(), "user");
        
        // 2. 调用AI服务
        String aiResponse = callAIService(request.getMessage(), request.getHistory());
        
        // 3. 保存AI回复
        saveMessage(request.getChatId(), aiResponse, "ai");
        
        // 4. 返回结果
        return success(new AIResponse(aiResponse));
    } catch (Exception e) {
        return error("AI调用失败: " + e.getMessage());
    }
}
```

### 示例实现逻辑（Python）：
```python
@app.route('/chat/ai', methods=['POST'])
def call_ai():
    try:
        data = request.get_json()
        chat_id = data.get('chatId')
        message = data.get('message')
        history = data.get('history', [])
        
        # 1. 保存用户消息
        save_message(chat_id, message, 'user')
        
        # 2. 调用AI服务
        ai_response = call_ai_service(message, history)
        
        # 3. 保存AI回复
        save_message(chat_id, ai_response, 'ai')
        
        # 4. 返回结果
        return jsonify({
            'code': 0,
            'data': {'content': ai_response},
            'message': 'AI回复成功'
        })
    except Exception as e:
        return jsonify({
            'code': -1,
            'message': f'AI调用失败: {str(e)}'
        })
```

## 测试用例

### 创建对话测试
```bash
curl -X POST http://localhost:8080/chat/create \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{"title": "新对话", "userId": 123, "type": 1}'
```

### 获取历史测试
```bash
curl -X GET "http://localhost:8080/appChatHistory/ai?userId=123&type=1&pageSize=50" \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### 保存消息测试（可选）
```bash
curl -X POST http://localhost:8080/appChatHistory/add \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{"message": "你好", "messageType": "user", "userId": 123, "type": 1}'
```

### 删除对话测试
```bash
curl -X DELETE "http://localhost:8080/appChatHistory/ai?userId=123&type=1" \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### 调用AI测试（核心）
```bash
curl -X POST http://localhost:8080/chat/ai \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{"chatId": "chat_123", "message": "你好", "history": []}'
```

## 错误处理

### 常见错误码：
- `0`: 成功
- `-1`: 一般错误
- `-2`: 参数错误
- `-3`: 权限错误
- `-4`: 数据库错误
- `-5`: AI服务错误

### 错误响应示例：
```json
{
  "code": -1,
  "message": "用户未登录"
}
```

## 注意事项

1. **认证和授权**：所有接口都需要验证用户身份
2. **数据验证**：对用户输入进行过滤和验证
3. **错误处理**：返回合适的HTTP状态码和错误信息
4. **性能优化**：对话历史支持分页查询
5. **数据安全**：敏感信息加密存储
6. **监控告警**：添加接口调用监控和异常告警

## 总结

智能对话功能需要实现5个主要接口：
1. `POST /chat/create` - 创建智能对话
2. `GET /appChatHistory/ai` - 获取智能对话历史
3. `POST /appChatHistory/add` - 保存智能对话消息（可选）
4. `DELETE /appChatHistory/ai` - 删除智能对话历史
5. `POST /chat/ai` - 调用AI接口（核心，包含自动保存）

**核心优化：** AI接口自动处理消息保存，前端只需要一次API调用即可完成消息发送和保存，大大简化了实现逻辑并提高了性能。
