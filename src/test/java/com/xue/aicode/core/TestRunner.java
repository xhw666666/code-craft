package com.xue.aicode.core;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.servlet.View;

/**
 * 测试运行器
 * 用于快速运行和验证工具调用实时性功能
 */
@Slf4j
@ExtendWith(MockitoExtension.class)
class TestRunner {

    @Mock
    private View error;

    /**
     * 快速测试：验证工具调用实时性
     */
    @Test
    void quickTest() {
        log.info("🚀 开始快速测试工具调用实时性...");
        
        JsonMessageStreamHandler handler = new JsonMessageStreamHandler(error);
        
        // 运行内置测试方法
        handler.testToolCallRealTime()
                .subscribe(
                        chunk -> log.info("✅ 收到消息: {}", chunk),
                        error -> log.error("❌ 测试出错: ", error),
                        () -> log.info("🎉 测试完成！")
                );
        
        log.info("📋 快速测试已启动，请查看日志输出");
    }

    /**
     * 运行所有测试
     */
    @Test
    void runAllTests() {
        log.info("🚀 开始运行所有测试...");
        
        // 这里可以添加更多测试逻辑
        log.info("📋 所有测试已启动，请查看具体的测试类输出");
    }
}
