package com.xue.aicode.controller;

import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.xue.aicode.annotation.RateLimit;
import com.xue.aicode.common.BaseResponse;
import com.xue.aicode.common.ResultUtils;
import com.xue.aicode.config.aiServiceFactory.AiCodeGeneratorServiceFactory;
import com.xue.aicode.config.ratelimit.RateLimitType;
import com.xue.aicode.entity.ChatHistory;
import com.xue.aicode.entity.user.User;
import com.xue.aicode.exception.BusinessException;
import com.xue.aicode.exception.ErrorCode;
import com.xue.aicode.exception.ThrowUtils;
import com.xue.aicode.model.dto.chat.ChatMessageRequest;
import com.xue.aicode.model.enums.CodeGenTypeEnum;
import com.xue.aicode.model.vo.chat.ChatListItemVO;
import com.xue.aicode.service.AiCodeGeneratorService;
import com.xue.aicode.service.ChatHistoryService;
import com.xue.aicode.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/chat")
@Tag(name = "用户对话", description = "Chat 模块：创建、删除、列表、历史查询与对话发送（SSE）")
@Slf4j
public class ChatController {

    @Resource
    private ChatHistoryService chatHistoryService;

    @Resource
    private UserService userService;

    @Resource
    AiCodeGeneratorServiceFactory aiCodeGeneratorServiceFactory;

    @Operation(summary = "新增对话", description = "创建一个新的对话，返回对话ID")
    @ApiResponse(responseCode = "200", description = "创建成功",
            content = @Content(schema = @Schema(implementation = BaseResponse.class)))
    @PostMapping("/create")
    public BaseResponse<Long> createChat(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        Long chatId = chatHistoryService.createChat(loginUser.getId());
        return ResultUtils.success(chatId);
    }

    @Operation(summary = "删除对话", description = "根据对话ID删除对话，仅能删除本人对话")
    @ApiResponse(responseCode = "200", description = "删除成功",
            content = @Content(schema = @Schema(implementation = BaseResponse.class)))
    @PostMapping("/delete/{chatId}")
    public BaseResponse<Boolean> deleteChat(@PathVariable Long chatId, HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        boolean result = chatHistoryService.deleteChat(chatId, loginUser.getId());
        return ResultUtils.success(result);
    }

    @Operation(summary = "查询对话列表", description = "返回当前用户的对话简要信息（ID、标题、最近编辑时间）")
    @ApiResponse(responseCode = "200", description = "查询成功",
            content = @Content(schema = @Schema(implementation = BaseResponse.class)))
    @GetMapping("/list")
    public BaseResponse<List<ChatListItemVO>> listChats(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        return ResultUtils.success(chatHistoryService.listUserChats(loginUser.getId()));
    }

    @Operation(summary = "分页查询对话历史", description = "按时间倒序分页查询指定对话的消息记录，区分用户/AI/错误消息")
    @Parameters({
            @Parameter(name = "chatId", description = "对话ID", required = true),
            @Parameter(name = "pageNumber", description = "页码（从1开始）", required = false),
            @Parameter(name = "pageSize", description = "每页大小（默认10）", required = false)
    })
    @ApiResponse(responseCode = "200", description = "查询成功",
            content = @Content(schema = @Schema(implementation = BaseResponse.class)))
    @GetMapping("/history")
    public BaseResponse<com.mybatisflex.core.paginate.Page<com.xue.aicode.entity.ChatHistory>> pageHistory(@RequestParam Long chatId,
                                                                                                           @RequestParam(defaultValue = "1") int pageNumber,
                                                                                                           @RequestParam(defaultValue = "10") int pageSize,
                                                                                                           HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        return ResultUtils.success(chatHistoryService.pageChatMessages(chatId, pageNumber, pageSize, loginUser.getId()));
    }

    @Operation(summary = "发送消息（SSE）", description = "发送用户消息进行对话，首次对话会自动创建并异步生成标题；响应为SSE流，data字段包裹JSON字符串，其中d为AI回复增量，额外会发送一次包含标题的事件")
    @ApiResponse(responseCode = "200", description = "流式返回",
            content = @Content(schema = @Schema(implementation = String.class)))
    @PostMapping(value = "/send", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @RateLimit(limitType = RateLimitType.USER, time = 60, message = "对话过于频繁，请稍后再试")
    public Flux<ServerSentEvent<String>> send(@RequestBody ChatMessageRequest req, HttpServletRequest request) {
        if (req == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求不能为空");
        }
        ThrowUtils.throwIf(StrUtil.isBlank(req.getMessage()), ErrorCode.PARAMS_ERROR, "用户消息不能为空");
        User loginUser = userService.getLoginUser(request);

        Long chatId = null;
        if (StrUtil.isNotBlank(req.getChatId())) {
            try {
                chatId = Long.parseLong(req.getChatId());
            } catch (NumberFormatException e) {
                ThrowUtils.throwIf(true, ErrorCode.PARAMS_ERROR, "chatId 非法");
            }
        }
        boolean isFirstMessage = false;
        if (chatId == null) {
            // 未传 chatId，首次对话，直接创建
            chatId = chatHistoryService.createChat(loginUser.getId());
            isFirstMessage = true;
        } else {
            // 传了 chatId，则判断该对话是否还没有历史消息（认为是首次对话）
            try {
                Page<ChatHistory> page =
                        chatHistoryService.pageChatMessages(chatId, 1, 1, loginUser.getId());
                isFirstMessage = (page.getTotalRow() == 0);
            } catch (Exception ignored) {
                // 如果判断失败，不影响正常对话，仅视为非首次
            }
        }
        if (chatId == null) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "对话创建失败");
        }

        // 保存用户消息（异步不阻塞流返回）
        final long finalChatId = chatId.longValue();
        String userMessage = req.getMessage();
        CompletableFuture.runAsync(() -> chatHistoryService.saveUserMessage(finalChatId, userMessage, loginUser.getId()));

        // 标题异步生成（仅首次消息）
        final CompletableFuture<String> titleFuture = isFirstMessage
                ? chatHistoryService.updateChatTitleAsync(chatId, userMessage, loginUser.getId())
                : null;

        // 组装流式响应
        StringBuilder full = new StringBuilder();
        AiCodeGeneratorService aiCodeGeneratorService = aiCodeGeneratorServiceFactory.getAiCodeGeneratorService(finalChatId, CodeGenTypeEnum.CHAT_GEN);
        Flux<String> contentFlux = aiCodeGeneratorService.chatWithUser(finalChatId, userMessage)
                .doOnNext(full::append)
                .doOnComplete(() -> java.util.concurrent.CompletableFuture.runAsync(() -> chatHistoryService.saveAiMessage(finalChatId, full.toString(), loginUser.getId())))
                .doOnError(error -> java.util.concurrent.CompletableFuture.runAsync(() -> chatHistoryService.saveErrorMessage(finalChatId, "AI回复失败: " + error.getMessage(), loginUser.getId())));

        // 转换为前端期望的包装并追加标题事件与结束事件
        Flux<ServerSentEvent<String>> streamSse = contentFlux
                .map(chunk -> {
                    String json = cn.hutool.json.JSONUtil.toJsonStr(Map.of("d", chunk));
                    return ServerSentEvent.<String>builder().data(json).build();
                });

        Flux<ServerSentEvent<String>> titleSse = (isFirstMessage && titleFuture != null)
                ? Flux.defer(() -> {
                    try {
                        String title = titleFuture.get();
                        String titleJson = cn.hutool.json.JSONUtil.toJsonStr(Map.of("event", "title", "title", title, "chatId", finalChatId));
                        return Flux.just(ServerSentEvent.<String>builder().data(titleJson).build());
                    } catch (Exception e) {
                        return Flux.empty();
                    }
                })
                : Flux.empty();

        Flux<ServerSentEvent<String>> doneSse = Flux.just(ServerSentEvent.<String>builder().event("done").data("").build());

        return streamSse.concatWith(titleSse).concatWith(doneSse);
    }

    @Operation(summary = "发送消息（SSE，GET）", description = "与 POST /chat/send 一致，使用查询参数：chatId（可选）、message（必填）")
    @GetMapping(value = "/send", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> sendGet(@RequestParam(required = false) String chatId,
                                                 @RequestParam String message,
                                                 HttpServletRequest request) {
        ChatMessageRequest req = new ChatMessageRequest();
        req.setChatId(chatId);
        req.setMessage(message);
        return send(req, request);
    }
}


