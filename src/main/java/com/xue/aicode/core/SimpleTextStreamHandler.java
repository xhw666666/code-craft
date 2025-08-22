package com.xue.aicode.core;

import com.xue.aicode.entity.user.User;
import com.xue.aicode.service.ChatHistoryService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

/**
 * @author xuehw
 * @version 1.0
 * @date 2025-08-20 15:02
 * @description :
 */
@Slf4j
@Component
public class SimpleTextStreamHandler {

    public Flux<String> handle(Flux<String> contentFlux, ChatHistoryService chatHistoryService,Long appId, User loginUser){
        // 7. 收集完整响应并保存到对话历史
        StringBuilder fullResponse = new StringBuilder();
        return contentFlux
                .doOnNext(chunk -> {
                            log.info("接收到代码片段：{}\n", chunk);
                            fullResponse.append(chunk);
                        }
                )
                .doOnComplete(() -> {
                    try {
                        // 保存AI消息到对话历史
                        if (!fullResponse.isEmpty()) {
                            chatHistoryService.saveAiMessage(appId, fullResponse.toString(), loginUser.getId());
                        }
                    } catch (Exception e) {
                        log.error("保存AI消息到对话历史失败，appId: {}, error: {}", appId, e.getMessage(), e);
                    }
                })
                .doOnError(throwable -> {
                    try {
                        // 保存错误消息到对话历史
                        chatHistoryService.saveErrorMessage(appId, "AI回复失败: " + throwable.getMessage(), loginUser.getId());
                    } catch (Exception e) {
                        log.error("保存错误消息到对话历史失败，appId: {}, error: {}", appId, e.getMessage(), e);
                    }
                });
    }
}
