package com.xue.aicode.core;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.xue.aicode.constant.AppConstant;
import com.xue.aicode.core.projectBuilder.VueProjectBuilder;
import com.xue.aicode.entity.aiResponse.*;
import com.xue.aicode.entity.user.User;
import com.xue.aicode.exception.BusinessException;
import com.xue.aicode.exception.ErrorCode;
import com.xue.aicode.exception.ThrowUtils;
import com.xue.aicode.service.ChatHistoryService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.View;
import reactor.core.publisher.Flux;

import java.util.HashSet;
import java.util.Set;

/**
 * @author xuehw
 * @version 1.0
 * @date 2025-08-20 15:05
 * @description :
 */
/**
 * JSON 消息流处理器
 * 处理 VUE_PROJECT 类型的复杂流式响应，包含工具调用信息
 */
@Slf4j
@Component
public class JsonMessageStreamHandler {

    private final View error;

    public JsonMessageStreamHandler(View error) {
        this.error = error;
    }

    /**
     * 处理 TokenStream（VUE_PROJECT）
     * 解析 JSON 消息并重组为完整的响应格式
     *
     * @param originFlux         原始流
     * @param chatHistoryService 聊天历史服务
     * @param appId              应用ID
     * @param loginUser          登录用户
     * @return 处理后的流
     */
    public Flux<String> handle(Flux<String> originFlux,
                               ChatHistoryService chatHistoryService,
                               long appId, User loginUser) {
        //创建一个用于保存对话历史的字符串构建器
        StringBuilder chatHistoryStringBuilder = new StringBuilder();
        //创建一个用于保存工具 ID 的集合
        HashSet<String> seenToolIds = new HashSet<>();
        return originFlux
                .flatMap(chunk -> {
                    // 使用 flatMap 来确保每个消息都能立即返回
                    String result = handleJsonMessageChunk(chunk, chatHistoryStringBuilder, seenToolIds);
                    if (StrUtil.isNotBlank(result)) {
                        return Flux.just(result);
                    } else {
                        return Flux.empty();
                    }
                })
                .doOnComplete(() -> {
                    //将收集到的消息存储到数据库中
                    chatHistoryService.saveAiMessage(appId, chatHistoryStringBuilder.toString(), loginUser.getId());
                })
                .doOnError(error ->{
                    String errMessage = "AI回复失败" + error.getMessage();
                    chatHistoryService.saveErrorMessage(appId, errMessage, loginUser.getId());
                });
    }

    /**
     * 测试工具调用信息的实时性
     * 这个方法用于验证工具调用信息是否能够立即返回
     */
    public Flux<String> testToolCallRealTime() {
        return Flux.create(sink -> {
            // 模拟工具调用请求
            ToolRequestMessage toolRequest = new ToolRequestMessage();
            toolRequest.setId("test-tool-1");
            toolRequest.setName("FileWriteTool");
            toolRequest.setArguments("{\"relativeFilePath\":\"test.js\",\"content\":\"console.log('test')\"}");
            
            // 立即发送工具调用信息
            String toolInfo = String.format("\n\n[%s] 🔧 正在调用工具: %s\n", 
                java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS")),
                toolRequest.getName());
            
            log.info("🧪 测试：发送工具调用信息: {}", toolInfo.trim());
            sink.next(toolInfo);
            
            // 模拟延迟后发送工具执行结果
            try {
                Thread.sleep(2000); // 2秒延迟
                
                String toolResult = String.format("\n[%s] ✅ 工具执行完成: %s\n", 
                    java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS")),
                    toolRequest.getName());
                
                log.info("🧪 测试：发送工具执行结果: {}", toolResult.trim());
                sink.next(toolResult);
                
                sink.complete();
            } catch (InterruptedException e) {
                log.error("测试延迟被中断", e);
                sink.error(e);
            }
        });
    }

    /**
     * 解析并收集 TokenStream 数据
     */
    private String handleJsonMessageChunk(String chunk, StringBuilder chatHistoryStringBuilder, Set<String> seenToolIds) {
        try {
            // 解析 JSON
            StreamMessage streamMessage = JSONUtil.toBean(chunk, StreamMessage.class);
            StreamMessageTypeEnum typeEnum = StreamMessageTypeEnum.getEnumByValue(streamMessage.getType());
            ThrowUtils.throwIf(typeEnum == null, new BusinessException(ErrorCode.PARAMS_ERROR, "消息类型不支持"));
            
            log.debug("🔍 处理消息类型: {}, 原始数据: {}", typeEnum, chunk.substring(0, Math.min(100, chunk.length())));
            
            switch (typeEnum) {
                case AI_RESPONSE -> {
                    AiResponseMessage aiMessage = JSONUtil.toBean(chunk, AiResponseMessage.class);
                    String data = aiMessage.getData();
                    // 直接拼接响应
                    chatHistoryStringBuilder.append(data);
                    log.debug("📝 AI响应消息，长度: {}", data.length());
                    return data;
                }
                case TOOL_REQUEST -> {
                    ToolRequestMessage toolRequestMessage = JSONUtil.toBean(chunk, ToolRequestMessage.class);
                    String toolId = toolRequestMessage.getId();
                    log.info("🔧 JsonMessageStreamHandler 收到工具调用请求: {} (ID: {})", toolRequestMessage.getName(), toolId);
                    // 检查是否是第一次看到这个工具 ID
                    if (toolId != null && !seenToolIds.contains(toolId)) {
                        // 第一次调用这个工具，记录 ID 并完整返回工具信息
                        seenToolIds.add(toolId);
                        // 实时输出工具调用信息，不等待工具执行完成
                        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
                        String toolInfo = String.format("\n\n[%s] 🔧 正在调用工具: %s\n", timestamp, toolRequestMessage.getName());
                        chatHistoryStringBuilder.append(toolInfo);
                        log.info("🔧 立即返回工具调用信息: {}", toolInfo.trim());
                        return toolInfo;
                    } else {
                        // 不是第一次调用这个工具，直接返回空
                        log.info("🔧 跳过重复的工具调用: {} (ID: {})", toolRequestMessage.getName(), toolId);
                        return "";
                    }
                }
                case TOOL_EXECUTED -> {
                    ToolExecutedMessage toolExecutedMessage = JSONUtil.toBean(chunk, ToolExecutedMessage.class);
                    JSONObject jsonObject = JSONUtil.parseObj(toolExecutedMessage.getArguments());
                    String relativeFilePath = jsonObject.getStr("relativeFilePath");
                    String suffix = FileUtil.getSuffix(relativeFilePath);
                    String content = jsonObject.getStr("content");
                    
                    // 实时输出工具执行完成信息
                    String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
                    String toolResult = String.format("\n[%s] ✅ 工具执行完成: %s\n", timestamp, toolExecutedMessage.getName());
                    chatHistoryStringBuilder.append(toolResult);
                    
                    // 然后输出文件内容
                    String fileContent = String.format("""
                            📄 写入文件: %s
                            ```%s
                            %s
                            ```
                            """, relativeFilePath, suffix, content);
                    String output = String.format("\n\n%s\n\n", fileContent);
                    chatHistoryStringBuilder.append(output);
                    
                    log.info("✅ 工具执行完成，返回结果: {}", toolResult.trim());
                    // 返回工具执行完成信息和文件内容
                    return toolResult + output;
                }
                default -> {
                    log.error("不支持的消息类型: {}", typeEnum);
                    return "";
                }
            }
        } catch (Exception e) {
            log.error("处理JSON消息块时发生错误: {}", e.getMessage(), e);
            return "";
        }
    }
}

