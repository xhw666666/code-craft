# ChatHistory 对话历史模块

## 功能概述

ChatHistory 模块提供了完整的对话历史管理功能，包括对话历史的持久化存储、应用级别的数据隔离、对话历史查询和管理功能。

## 核心功能

### 1. 对话历史的持久化存储
- 用户发送消息时，自动保存用户消息到数据库
- AI 成功回复后，自动保存 AI 消息到数据库
- 即使 AI 回复失败，也会记录错误信息，确保对话的完整性

### 2. 应用级别的数据隔离
- 每个应用的对话历史都是独立的
- 删除应用时，自动关联删除该应用的所有对话历史，避免数据冗余

### 3. 对话历史查询
- 支持分页查看某个应用的对话历史
- 区分用户和 AI 消息
- 类似聊天软件的消息加载机制，每次加载最新 10 条消息
- 支持向前加载更多历史记录
- 仅应用创建者和管理员可见

### 4. 管理对话历史
- 管理员可以查看所有应用的对话历史
- 按照时间降序排序，便于内容监管
- 支持批量删除和条件查询

## 技术架构

### 实体类 (Entity)
- `ChatHistory`: 对话历史实体类，包含消息内容、类型、应用ID、用户ID等字段

### 枚举类 (Enum)
- `MessageTypeEnum`: 消息类型枚举，定义用户消息、AI消息、错误消息三种类型

### 数据传输对象 (DTO)
- `ChatHistoryAddRequest`: 对话历史添加请求
- `ChatHistoryQueryRequest`: 对话历史查询请求

### 视图对象 (VO)
- `ChatHistoryVO`: 对话历史视图对象，包含消息类型文本、应用名称、用户昵称等扩展信息

### 服务层 (Service)
- `ChatHistoryService`: 对话历史服务接口
- `ChatHistoryServiceImpl`: 对话历史服务实现类

### 控制层 (Controller)
- `ChatHistoryController`: 对话历史管理控制器
- `ChatManageController`: 管理员对话历史管理控制器
- `AppController`: 应用控制器中集成了对话历史相关功能

## API 接口

### 对话历史管理接口

#### 1. 添加对话历史
```
POST /appChatHistory/add
```

#### 2. 获取对话历史
```
GET /appChatHistory/get?id={id}
```

#### 3. 获取对话历史VO
```
GET /appChatHistory/get/vo?id={id}
```

#### 4. 删除对话历史
```
POST /appChatHistory/delete
```

#### 5. 分页获取应用的对话历史
```
POST /appChatHistory/app/{appId}/list/page/vo
```

#### 6. 保存用户消息
```
POST /appChatHistory/save/user/message?appId={appId}&message={message}
```

#### 7. 保存AI消息
```
POST /appChatHistory/save/ai/message?appId={appId}&message={message}
```

#### 8. 保存错误消息
```
POST /appChatHistory/save/error/message?appId={appId}&message={message}
```

### 管理员接口

#### 1. 管理员分页获取对话历史列表
```
POST /chat/manage/list/page/vo
```

#### 2. 管理员查看对话历史详情
```
GET /chat/manage/get?id={id}
```

#### 3. 管理员删除对话历史
```
POST /chat/manage/delete
```

#### 4. 管理员批量删除对话历史
```
POST /chat/manage/batch/delete
```

#### 5. 管理员删除应用的对话历史
```
POST /chat/manage/delete/by/app?appId={appId}
```

### 应用相关接口

#### 1. 获取应用的对话历史
```
POST /app/{appId}/chat/history
```

## 使用示例

### 1. 前端进入应用页面时加载对话历史

```javascript
// 加载应用的对话历史
const loadChatHistory = async (appId) => {
  const response = await fetch(`/app/${appId}/chat/history`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({
      pageNum: 1,
      pageSize: 10
    })
  });
  
  const result = await response.json();
  if (result.code === 0) {
    const appChatHistory = result.data.records;
    if (appChatHistory.length > 0) {
      // 有历史记录，直接展示
      displayChatHistory(appChatHistory);
    } else {
      // 没有历史记录，发送初始化提示词
      sendInitialPrompt(appId);
    }
  }
};
```

### 2. 发送消息时自动保存

```javascript
// 发送消息
const sendMessage = async (appId, message) => {
  // 用户消息会在后端自动保存
  const response = await fetch(`/app/chat/gen/code?appId=${appId}&message=${encodeURIComponent(message)}`);
  
  // AI回复也会在后端自动保存
  const reader = response.body.getReader();
  let fullResponse = '';
  
  while (true) {
    const { done, value } = await reader.read();
    if (done) break;
    
    const chunk = new TextDecoder().decode(value);
    fullResponse += chunk;
    // 实时显示AI回复
    displayAiResponse(chunk);
  }
};
```

## 数据库设计

### chat_history 表结构

```sql
CREATE TABLE `chat_history` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `message` text NOT NULL COMMENT '消息内容',
  `messageType` varchar(10) NOT NULL COMMENT '消息类型：user/ai/error',
  `appId` bigint NOT NULL COMMENT '应用id',
  `userId` bigint NOT NULL COMMENT '用户id',
  `createTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updateTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `isDelete` tinyint NOT NULL DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_app_id` (`appId`),
  KEY `idx_user_id` (`userId`),
  KEY `idx_create_time` (`createTime`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='对话历史';
```

## 权限控制

### 用户权限
- 普通用户只能查看和操作自己创建的应用的对话历史
- 用户只能删除自己的对话历史记录

### 管理员权限
- 管理员可以查看所有应用的对话历史
- 管理员可以删除任意对话历史记录
- 管理员可以批量删除对话历史
- 管理员可以删除指定应用的所有对话历史

## 注意事项

1. **数据隔离**: 每个应用的对话历史都是独立的，确保数据安全
2. **自动保存**: 用户消息和AI回复都会自动保存，无需手动调用
3. **错误处理**: AI回复失败时也会记录错误信息，保证对话完整性
4. **性能优化**: 使用分页查询，避免一次性加载大量数据
5. **权限验证**: 所有接口都有相应的权限验证，确保数据安全

## 扩展功能

### 1. 消息搜索
支持按消息内容进行模糊搜索，方便用户查找历史对话。

### 2. 消息导出
支持将对话历史导出为文件，便于备份和分析。

### 3. 消息统计
提供对话历史的数据统计功能，如消息数量、对话时长等。

### 4. 消息标签
支持为重要消息添加标签，便于分类管理。

## 测试

运行测试类 `ChatHistoryTest` 来验证模块功能：

```bash
mvn test -Dtest=ChatHistoryTest
```

测试内容包括：
- 消息类型枚举测试
- 消息保存功能测试
- 查询包装器测试
- 视图对象转换测试

