# JsonMessageStreamHandler 测试说明

## 概述

本测试套件用于验证 `JsonMessageStreamHandler` 的工具调用实时性功能，确保工具调用信息能够立即返回给前端，而不是等待工具执行完成。

## 测试文件说明

### 1. JsonMessageStreamHandlerTest.java
**单元测试类**，包含以下测试用例：

- `testToolCallRealTime()` - 测试工具调用信息的实时性
- `testDuplicateToolCallHandling()` - 测试重复工具调用的处理
- `testToolExecutedMessageFormatting()` - 测试工具执行结果的格式化
- `testErrorHandling()` - 测试错误处理
- `testBuiltInTestMethod()` - 测试内置的测试方法
- `testMessageProcessingRealTime()` - 测试消息处理的实时性

### 2. JsonMessageStreamHandlerIntegrationTest.java
**集成测试类**，包含以下测试用例：

- `testCompleteToolCallWorkflow()` - 完整的工具调用流程测试
- `testMultipleToolCalls()` - 多个工具调用场景测试
- `testMixedToolCallAndAiResponse()` - 混合场景测试
- `testPerformanceWithLargeMessageSet()` - 性能测试

### 3. TestRunner.java
**测试运行器**，提供快速测试功能。

## 如何运行测试

### 方法1：使用 IDE
1. 在 IDE 中打开项目
2. 右键点击测试类文件
3. 选择 "Run Test" 或 "Debug Test"

### 方法2：使用 Maven 命令
```bash
# 运行所有测试
mvn test

# 运行特定的测试类
mvn test -Dtest=JsonMessageStreamHandlerTest

# 运行特定的测试方法
mvn test -Dtest=JsonMessageStreamHandlerTest#testToolCallRealTime

# 运行集成测试
mvn test -Dtest=JsonMessageStreamHandlerIntegrationTest
```

### 方法3：快速测试
```bash
# 运行快速测试
mvn test -Dtest=TestRunner#quickTest
```

## 测试预期结果

### 成功标准
1. **工具调用信息实时显示**：工具调用信息应该在工具执行前就显示
2. **消息顺序正确**：工具调用 → AI响应 → 工具执行结果
3. **重复工具调用处理**：相同ID的工具调用不会重复显示
4. **错误处理**：无效消息应该被优雅地处理
5. **性能表现**：大量消息处理时间在合理范围内

### 日志输出示例
```
🔧 JsonMessageStreamHandler 收到工具调用请求: FileWriteTool (ID: tool-1)
🔧 立即返回工具调用信息: [15:30:45.123] 🔧 正在调用工具: FileWriteTool
📝 AI响应消息，长度: 25
✅ 工具执行完成，返回结果: [15:30:47.456] ✅ 工具执行完成: FileWriteTool
```

## 问题排查

### 常见问题
1. **测试超时**：检查网络连接和依赖服务
2. **编译错误**：确保所有依赖都已正确安装
3. **测试失败**：查看日志输出，检查消息格式是否正确

### 调试技巧
1. 启用详细日志：在 `application.yml` 中设置日志级别为 `DEBUG`
2. 使用断点：在关键方法处设置断点进行调试
3. 查看控制台输出：关注日志中的时间戳和消息内容

## 测试覆盖范围

- ✅ 工具调用实时性
- ✅ 消息格式处理
- ✅ 错误处理
- ✅ 性能测试
- ✅ 集成测试
- ✅ 边界条件测试

## 持续集成

这些测试可以集成到 CI/CD 流程中，确保代码质量：

```yaml
# GitHub Actions 示例
- name: Run Tests
  run: mvn test
```

## 扩展测试

如需添加新的测试用例，请遵循以下原则：
1. 测试方法名清晰描述测试目的
2. 使用 `@Test` 注解标记测试方法
3. 包含适当的断言验证结果
4. 添加详细的日志输出便于调试
