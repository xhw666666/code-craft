package com.xue.aicode.core;

import cn.hutool.json.JSONUtil;
import com.xue.aicode.entity.aiResponse.AiResponseMessage;
import com.xue.aicode.entity.aiResponse.ToolExecutedMessage;
import com.xue.aicode.entity.aiResponse.ToolRequestMessage;
import com.xue.aicode.entity.user.User;
import com.xue.aicode.service.AppChatHistoryService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.servlet.View;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * JsonMessageStreamHandler 测试类
 * 测试工具调用信息的实时性
 */
@Slf4j
@ExtendWith(MockitoExtension.class)
class JsonMessageStreamHandlerTest {

    @Mock
    private View error;

    @Mock
    private AppChatHistoryService appChatHistoryService;

    @Mock
    private User mockUser;

    private JsonMessageStreamHandler jsonMessageStreamHandler;

    @BeforeEach
    void setUp() {
        jsonMessageStreamHandler = new JsonMessageStreamHandler(error);
        when(mockUser.getId()).thenReturn(1L);
    }

    /**
     * 测试工具调用信息的实时性
     * 验证工具调用信息是否能够立即返回，而不是等待工具执行完成
     */
    @Test
    void testToolCallRealTime() throws InterruptedException {
        // 准备测试数据
        List<String> testMessages = createTestMessages();
        Flux<String> originFlux = Flux.fromIterable(testMessages);

        // 执行测试
        Flux<String> resultFlux = jsonMessageStreamHandler.handle(
                originFlux,
                appChatHistoryService,
                1L, 
                mockUser
        );

        // 收集结果
        List<String> results = new ArrayList<>();
        CountDownLatch latch = new CountDownLatch(1);
        
        resultFlux.subscribe(
                chunk -> {
                    log.info("收到消息块: {}", chunk);
                    results.add(chunk);
                },
                error -> {
                    log.error("测试出错: ", error);
                    latch.countDown();
                },
                () -> {
                    log.info("测试完成，共收到 {} 个消息", results.size());
                    latch.countDown();
                }
        );

        // 等待完成
        assertTrue(latch.await(10, TimeUnit.SECONDS), "测试超时");

        // 验证结果
        assertFalse(results.isEmpty(), "应该收到至少一个消息");
        
        // 验证第一个消息是工具调用信息
        String firstMessage = results.get(0);
        assertTrue(firstMessage.contains("🔧 正在调用工具"), "第一个消息应该是工具调用信息");
        assertTrue(firstMessage.contains("FileWriteTool"), "工具调用信息应该包含工具名称");

        // 验证聊天历史服务被调用
        verify(appChatHistoryService, times(1)).saveAiMessage(anyLong(), anyString(), anyLong());
    }

    /**
     * 测试重复工具调用的处理
     * 验证相同ID的工具调用不会重复返回
     */
    @Test
    void testDuplicateToolCallHandling() throws InterruptedException {
        // 准备包含重复工具调用的测试数据
        List<String> testMessages = createDuplicateToolCallMessages();
        Flux<String> originFlux = Flux.fromIterable(testMessages);

        // 执行测试
        Flux<String> resultFlux = jsonMessageStreamHandler.handle(
                originFlux,
                appChatHistoryService,
                1L, 
                mockUser
        );

        // 收集结果
        List<String> results = new ArrayList<>();
        CountDownLatch latch = new CountDownLatch(1);
        
        resultFlux.subscribe(
                chunk -> {
                    log.info("收到消息块: {}", chunk);
                    results.add(chunk);
                },
                error -> {
                    log.error("测试出错: ", error);
                    latch.countDown();
                },
                () -> {
                    log.info("测试完成，共收到 {} 个消息", results.size());
                    latch.countDown();
                }
        );

        // 等待完成
        assertTrue(latch.await(10, TimeUnit.SECONDS), "测试超时");

        // 验证结果 - 应该只有一个工具调用信息
        long toolCallCount = results.stream()
                .filter(chunk -> chunk.contains("🔧 正在调用工具"))
                .count();
        assertEquals(1, toolCallCount, "应该只有一个工具调用信息");
    }

    /**
     * 测试工具执行结果的格式化
     * 验证工具执行结果是否正确格式化
     */
    @Test
    void testToolExecutedMessageFormatting() throws InterruptedException {
        // 准备工具执行结果消息
        List<String> testMessages = createToolExecutedMessages();
        Flux<String> originFlux = Flux.fromIterable(testMessages);

        // 执行测试
        Flux<String> resultFlux = jsonMessageStreamHandler.handle(
                originFlux,
                appChatHistoryService,
                1L, 
                mockUser
        );

        // 收集结果
        List<String> results = new ArrayList<>();
        CountDownLatch latch = new CountDownLatch(1);
        
        resultFlux.subscribe(
                chunk -> {
                    log.info("收到工具执行结果: {}", chunk);
                    results.add(chunk);
                },
                error -> {
                    log.error("测试出错: ", error);
                    latch.countDown();
                },
                () -> {
                    log.info("测试完成，共收到 {} 个消息", results.size());
                    latch.countDown();
                }
        );

        // 等待完成
        assertTrue(latch.await(10, TimeUnit.SECONDS), "测试超时");

        // 验证结果
        assertFalse(results.isEmpty(), "应该收到工具执行结果");
        String result = results.get(0);
        assertTrue(result.contains("✅ 工具执行完成"), "应该包含工具执行完成信息");
        assertTrue(result.contains("📄 写入文件"), "应该包含文件写入信息");
        assertTrue(result.contains("test.js"), "应该包含文件名");
        assertTrue(result.contains("console.log('test')"), "应该包含文件内容");
    }

    /**
     * 测试错误处理
     * 验证无效JSON消息的处理
     */
    @Test
    void testErrorHandling() throws InterruptedException {
        // 准备无效的测试数据
        List<String> invalidMessages = List.of("invalid json", "another invalid");
        Flux<String> originFlux = Flux.fromIterable(invalidMessages);

        // 执行测试
        Flux<String> resultFlux = jsonMessageStreamHandler.handle(
                originFlux,
                appChatHistoryService,
                1L, 
                mockUser
        );

        // 收集结果
        List<String> results = new ArrayList<>();
        CountDownLatch latch = new CountDownLatch(1);
        
        resultFlux.subscribe(
                chunk -> {
                    log.info("收到消息块: {}", chunk);
                    results.add(chunk);
                },
                error -> {
                    log.error("测试出错: ", error);
                    latch.countDown();
                },
                () -> {
                    log.info("测试完成，共收到 {} 个消息", results.size());
                    latch.countDown();
                }
        );

        // 等待完成
        assertTrue(latch.await(10, TimeUnit.SECONDS), "测试超时");

        // 验证结果 - 应该优雅地处理错误，不抛出异常
        assertTrue(results.isEmpty(), "无效消息应该被忽略");
    }

    /**
     * 测试内置的测试方法
     */
    @Test
    void testBuiltInTestMethod() throws InterruptedException {
        // 执行内置的测试方法
        Flux<String> testFlux = jsonMessageStreamHandler.testToolCallRealTime();

        // 收集结果
        List<String> results = new ArrayList<>();
        CountDownLatch latch = new CountDownLatch(1);
        
        testFlux.subscribe(
                chunk -> {
                    log.info("内置测试 - 收到消息: {}", chunk);
                    results.add(chunk);
                },
                error -> {
                    log.error("内置测试出错: ", error);
                    latch.countDown();
                },
                () -> {
                    log.info("内置测试完成，共收到 {} 个消息", results.size());
                    latch.countDown();
                }
        );

        // 等待完成
        assertTrue(latch.await(10, TimeUnit.SECONDS), "内置测试超时");

        // 验证结果
        assertEquals(2, results.size(), "应该收到2个消息");
        
        // 第一个消息应该是工具调用信息
        assertTrue(results.get(0).contains("🔧 正在调用工具"), "第一个消息应该是工具调用信息");
        assertTrue(results.get(0).contains("FileWriteTool"), "工具调用信息应该包含工具名称");
        
        // 第二个消息应该是工具执行结果
        assertTrue(results.get(1).contains("✅ 工具执行完成"), "第二个消息应该是工具执行结果");
        assertTrue(results.get(1).contains("FileWriteTool"), "工具执行结果应该包含工具名称");
    }

    /**
     * 测试消息处理的实时性
     * 验证消息是否按顺序实时处理
     */
    @Test
    void testMessageProcessingRealTime() throws InterruptedException {
        // 准备测试数据
        List<String> testMessages = createTestMessages();
        Flux<String> originFlux = Flux.fromIterable(testMessages);

        // 执行测试
        Flux<String> resultFlux = jsonMessageStreamHandler.handle(
                originFlux,
                appChatHistoryService,
                1L, 
                mockUser
        );

        // 收集结果并记录时间
        List<String> results = new ArrayList<>();
        List<Long> timestamps = new ArrayList<>();
        CountDownLatch latch = new CountDownLatch(1);
        
        resultFlux.subscribe(
                chunk -> {
                    long timestamp = System.currentTimeMillis();
                    log.info("[{}] 收到消息块: {}", timestamp, chunk);
                    results.add(chunk);
                    timestamps.add(timestamp);
                },
                error -> {
                    log.error("测试出错: ", error);
                    latch.countDown();
                },
                () -> {
                    log.info("测试完成，共收到 {} 个消息", results.size());
                    latch.countDown();
                }
        );

        // 等待完成
        assertTrue(latch.await(10, TimeUnit.SECONDS), "测试超时");

        // 验证消息按顺序处理
        assertTrue(results.size() >= 2, "应该至少收到2个消息");
        
        // 验证时间戳是递增的（消息按顺序处理）
        for (int i = 1; i < timestamps.size(); i++) {
            assertTrue(timestamps.get(i) >= timestamps.get(i - 1), 
                    "消息应该按时间顺序处理");
        }
    }

    /**
     * 创建测试消息数据
     */
    private List<String> createTestMessages() {
        List<String> messages = new ArrayList<>();

        // 1. 工具调用请求消息
        ToolRequestMessage toolRequest = new ToolRequestMessage();
        toolRequest.setId("tool-1");
        toolRequest.setName("FileWriteTool");
        toolRequest.setArguments("{\"relativeFilePath\":\"test.js\",\"content\":\"console.log('test')\"}");
        messages.add(JSONUtil.toJsonStr(toolRequest));

        // 2. AI响应消息
        AiResponseMessage aiResponse = new AiResponseMessage("Hello, this is an AI response.");
        messages.add(JSONUtil.toJsonStr(aiResponse));

        // 3. 工具执行完成消息
        ToolExecutedMessage toolExecuted = new ToolExecutedMessage();
        toolExecuted.setId("tool-1");
        toolExecuted.setName("FileWriteTool");
        toolExecuted.setArguments("{\"relativeFilePath\":\"test.js\",\"content\":\"console.log('test')\"}");
        toolExecuted.setResult("File written successfully");
        messages.add(JSONUtil.toJsonStr(toolExecuted));

        return messages;
    }

    /**
     * 创建包含重复工具调用的测试消息
     */
    private List<String> createDuplicateToolCallMessages() {
        List<String> messages = new ArrayList<>();

        // 第一次工具调用
        ToolRequestMessage toolRequest1 = new ToolRequestMessage();
        toolRequest1.setId("tool-1");
        toolRequest1.setName("FileWriteTool");
        toolRequest1.setArguments("{\"relativeFilePath\":\"test1.js\",\"content\":\"console.log('test1')\"}");
        messages.add(JSONUtil.toJsonStr(toolRequest1));

        // AI响应
        AiResponseMessage aiResponse = new AiResponseMessage("AI响应内容");
        messages.add(JSONUtil.toJsonStr(aiResponse));

        // 第二次相同ID的工具调用（应该被跳过）
        ToolRequestMessage toolRequest2 = new ToolRequestMessage();
        toolRequest2.setId("tool-1"); // 相同的ID
        toolRequest2.setName("FileWriteTool");
        toolRequest2.setArguments("{\"relativeFilePath\":\"test2.js\",\"content\":\"console.log('test2')\"}");
        messages.add(JSONUtil.toJsonStr(toolRequest2));

        return messages;
    }

    /**
     * 创建工具执行结果消息
     */
    private List<String> createToolExecutedMessages() {
        List<String> messages = new ArrayList<>();

        ToolExecutedMessage toolExecuted = new ToolExecutedMessage();
        toolExecuted.setId("tool-1");
        toolExecuted.setName("FileWriteTool");
        toolExecuted.setArguments("{\"relativeFilePath\":\"test.js\",\"content\":\"console.log('test')\"}");
        toolExecuted.setResult("File written successfully");
        messages.add(JSONUtil.toJsonStr(toolExecuted));

        return messages;
    }
}
