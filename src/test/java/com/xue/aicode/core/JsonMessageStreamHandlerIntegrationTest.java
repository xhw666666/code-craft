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
 * JsonMessageStreamHandler 集成测试类
 * 测试完整的工具调用流程
 */
@Slf4j
@ExtendWith(MockitoExtension.class)
class JsonMessageStreamHandlerIntegrationTest {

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
     * 集成测试：完整的工具调用流程
     * 模拟真实的工具调用场景
     */
    @Test
    void testCompleteToolCallWorkflow() throws InterruptedException {
        // 准备完整的测试数据流
        List<String> testMessages = createCompleteWorkflowMessages();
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
                    log.info("集成测试 - 收到消息: {}", chunk);
                    results.add(chunk);
                },
                error -> {
                    log.error("集成测试出错: ", error);
                    latch.countDown();
                },
                () -> {
                    log.info("集成测试完成，共收到 {} 个消息", results.size());
                    latch.countDown();
                }
        );

        // 等待完成
        assertTrue(latch.await(10, TimeUnit.SECONDS), "集成测试超时");

        // 验证结果
        assertTrue(results.size() >= 3, "应该至少收到3个消息");

        // 验证消息顺序和内容
        boolean hasToolCall = false;
        boolean hasAiResponse = false;
        boolean hasToolExecuted = false;

        for (String result : results) {
            if (result.contains("🔧 正在调用工具")) {
                hasToolCall = true;
                assertTrue(result.contains("FileWriteTool"), "工具调用信息应该包含工具名称");
            } else if (result.contains("Hello") || result.contains("AI")) {
                hasAiResponse = true;
            } else if (result.contains("✅ 工具执行完成")) {
                hasToolExecuted = true;
                assertTrue(result.contains("📄 写入文件"), "工具执行结果应该包含文件信息");
                assertTrue(result.contains("test.js"), "应该包含文件名");
            }
        }

        assertTrue(hasToolCall, "应该包含工具调用信息");
        assertTrue(hasAiResponse, "应该包含AI响应");
        assertTrue(hasToolExecuted, "应该包含工具执行结果");

        // 验证聊天历史服务被调用
        verify(appChatHistoryService, times(1)).saveAiMessage(anyLong(), anyString(), anyLong());
    }

    /**
     * 测试多个工具调用的场景
     */
    @Test
    void testMultipleToolCalls() throws InterruptedException {
        // 准备多个工具调用的测试数据
        List<String> testMessages = createMultipleToolCallsMessages();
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
                    log.info("多工具测试 - 收到消息: {}", chunk);
                    results.add(chunk);
                },
                error -> {
                    log.error("多工具测试出错: ", error);
                    latch.countDown();
                },
                () -> {
                    log.info("多工具测试完成，共收到 {} 个消息", results.size());
                    latch.countDown();
                }
        );

        // 等待完成
        assertTrue(latch.await(10, TimeUnit.SECONDS), "多工具测试超时");

        // 验证结果
        long toolCallCount = results.stream()
                .filter(chunk -> chunk.contains("🔧 正在调用工具"))
                .count();
        assertEquals(2, toolCallCount, "应该有两个工具调用信息");

        long toolExecutedCount = results.stream()
                .filter(chunk -> chunk.contains("✅ 工具执行完成"))
                .count();
        assertEquals(2, toolExecutedCount, "应该有两个工具执行完成信息");
    }

    /**
     * 测试工具调用和AI响应混合的场景
     */
    @Test
    void testMixedToolCallAndAiResponse() throws InterruptedException {
        // 准备混合场景的测试数据
        List<String> testMessages = createMixedScenarioMessages();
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
                    log.info("混合场景测试 - 收到消息: {}", chunk);
                    results.add(chunk);
                },
                error -> {
                    log.error("混合场景测试出错: ", error);
                    latch.countDown();
                },
                () -> {
                    log.info("混合场景测试完成，共收到 {} 个消息", results.size());
                    latch.countDown();
                }
        );

        // 等待完成
        assertTrue(latch.await(10, TimeUnit.SECONDS), "混合场景测试超时");

        // 验证结果
        assertTrue(results.size() >= 4, "应该至少收到4个消息");

        // 验证消息类型
        boolean hasAiResponse1 = false;
        boolean hasToolCall = false;
        boolean hasAiResponse2 = false;
        boolean hasToolExecuted = false;

        for (String result : results) {
            if (result.contains("First AI response")) {
                hasAiResponse1 = true;
            } else if (result.contains("🔧 正在调用工具")) {
                hasToolCall = true;
            } else if (result.contains("Second AI response")) {
                hasAiResponse2 = true;
            } else if (result.contains("✅ 工具执行完成")) {
                hasToolExecuted = true;
            }
        }

        assertTrue(hasAiResponse1, "应该包含第一个AI响应");
        assertTrue(hasToolCall, "应该包含工具调用");
        assertTrue(hasAiResponse2, "应该包含第二个AI响应");
        assertTrue(hasToolExecuted, "应该包含工具执行结果");
    }

    /**
     * 测试性能：大量消息的处理
     */
    @Test
    void testPerformanceWithLargeMessageSet() throws InterruptedException {
        // 准备大量测试数据
        List<String> testMessages = createLargeMessageSet();
        Flux<String> originFlux = Flux.fromIterable(testMessages);

        long startTime = System.currentTimeMillis();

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
                    results.add(chunk);
                },
                error -> {
                    log.error("性能测试出错: ", error);
                    latch.countDown();
                },
                () -> {
                    long endTime = System.currentTimeMillis();
                    log.info("性能测试完成，处理 {} 个消息，耗时 {} ms", results.size(), endTime - startTime);
                    latch.countDown();
                }
        );

        // 等待完成
        assertTrue(latch.await(30, TimeUnit.SECONDS), "性能测试超时");

        // 验证结果
        assertTrue(results.size() > 0, "应该处理了消息");
        assertTrue(System.currentTimeMillis() - startTime < 10000, "处理时间应该在10秒内");
    }

    /**
     * 创建完整的工具调用流程消息
     */
    private List<String> createCompleteWorkflowMessages() {
        List<String> messages = new ArrayList<>();

        // 1. 工具调用请求
        ToolRequestMessage toolRequest = new ToolRequestMessage();
        toolRequest.setId("tool-1");
        toolRequest.setName("FileWriteTool");
        toolRequest.setArguments("{\"relativeFilePath\":\"test.js\",\"content\":\"console.log('test')\"}");
        messages.add(JSONUtil.toJsonStr(toolRequest));

        // 2. AI响应
        AiResponseMessage aiResponse = new AiResponseMessage("Hello, I'm processing your request.");
        messages.add(JSONUtil.toJsonStr(aiResponse));

        // 3. 工具执行完成
        ToolExecutedMessage toolExecuted = new ToolExecutedMessage();
        toolExecuted.setId("tool-1");
        toolExecuted.setName("FileWriteTool");
        toolExecuted.setArguments("{\"relativeFilePath\":\"test.js\",\"content\":\"console.log('test')\"}");
        toolExecuted.setResult("File written successfully");
        messages.add(JSONUtil.toJsonStr(toolExecuted));

        return messages;
    }

    /**
     * 创建多个工具调用的消息
     */
    private List<String> createMultipleToolCallsMessages() {
        List<String> messages = new ArrayList<>();

        // 第一个工具调用
        ToolRequestMessage toolRequest1 = new ToolRequestMessage();
        toolRequest1.setId("tool-1");
        toolRequest1.setName("FileWriteTool");
        toolRequest1.setArguments("{\"relativeFilePath\":\"file1.js\",\"content\":\"console.log('file1')\"}");
        messages.add(JSONUtil.toJsonStr(toolRequest1));

        // 第二个工具调用
        ToolRequestMessage toolRequest2 = new ToolRequestMessage();
        toolRequest2.setId("tool-2");
        toolRequest2.setName("ImageSearchTool");
        toolRequest2.setArguments("{\"query\":\"logo\",\"count\":5}");
        messages.add(JSONUtil.toJsonStr(toolRequest2));

        // 第一个工具执行完成
        ToolExecutedMessage toolExecuted1 = new ToolExecutedMessage();
        toolExecuted1.setId("tool-1");
        toolExecuted1.setName("FileWriteTool");
        toolExecuted1.setArguments("{\"relativeFilePath\":\"file1.js\",\"content\":\"console.log('file1')\"}");
        toolExecuted1.setResult("File written successfully");
        messages.add(JSONUtil.toJsonStr(toolExecuted1));

        // 第二个工具执行完成
        ToolExecutedMessage toolExecuted2 = new ToolExecutedMessage();
        toolExecuted2.setId("tool-2");
        toolExecuted2.setName("ImageSearchTool");
        toolExecuted2.setArguments("{\"query\":\"logo\",\"count\":5}");
        toolExecuted2.setResult("Found 5 images");
        messages.add(JSONUtil.toJsonStr(toolExecuted2));

        return messages;
    }

    /**
     * 创建混合场景的消息
     */
    private List<String> createMixedScenarioMessages() {
        List<String> messages = new ArrayList<>();

        // 第一个AI响应
        AiResponseMessage aiResponse1 = new AiResponseMessage("First AI response");
        messages.add(JSONUtil.toJsonStr(aiResponse1));

        // 工具调用
        ToolRequestMessage toolRequest = new ToolRequestMessage();
        toolRequest.setId("tool-1");
        toolRequest.setName("FileWriteTool");
        toolRequest.setArguments("{\"relativeFilePath\":\"mixed.js\",\"content\":\"console.log('mixed')\"}");
        messages.add(JSONUtil.toJsonStr(toolRequest));

        // 第二个AI响应
        AiResponseMessage aiResponse2 = new AiResponseMessage("Second AI response");
        messages.add(JSONUtil.toJsonStr(aiResponse2));

        // 工具执行完成
        ToolExecutedMessage toolExecuted = new ToolExecutedMessage();
        toolExecuted.setId("tool-1");
        toolExecuted.setName("FileWriteTool");
        toolExecuted.setArguments("{\"relativeFilePath\":\"mixed.js\",\"content\":\"console.log('mixed')\"}");
        toolExecuted.setResult("File written successfully");
        messages.add(JSONUtil.toJsonStr(toolExecuted));

        return messages;
    }

    /**
     * 创建大量消息用于性能测试
     */
    private List<String> createLargeMessageSet() {
        List<String> messages = new ArrayList<>();

        for (int i = 0; i < 100; i++) {
            // AI响应
            AiResponseMessage aiResponse = new AiResponseMessage("AI response " + i);
            messages.add(JSONUtil.toJsonStr(aiResponse));

            // 工具调用
            ToolRequestMessage toolRequest = new ToolRequestMessage();
            toolRequest.setId("tool-" + i);
            toolRequest.setName("FileWriteTool");
            toolRequest.setArguments("{\"relativeFilePath\":\"file" + i + ".js\",\"content\":\"console.log('file" + i + "')\"}");
            messages.add(JSONUtil.toJsonStr(toolRequest));

            // 工具执行完成
            ToolExecutedMessage toolExecuted = new ToolExecutedMessage();
            toolExecuted.setId("tool-" + i);
            toolExecuted.setName("FileWriteTool");
            toolExecuted.setArguments("{\"relativeFilePath\":\"file" + i + ".js\",\"content\":\"console.log('file" + i + "')\"}");
            toolExecuted.setResult("File " + i + " written successfully");
            messages.add(JSONUtil.toJsonStr(toolExecuted));
        }

        return messages;
    }
}
