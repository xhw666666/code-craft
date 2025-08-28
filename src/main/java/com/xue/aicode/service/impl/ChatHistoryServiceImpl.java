package com.xue.aicode.service.impl;

import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.xue.aicode.entity.ChatHistory;
import com.xue.aicode.entity.chat.Chat;
import com.xue.aicode.exception.BusinessException;
import com.xue.aicode.exception.ErrorCode;
import com.xue.aicode.mapper.ChatHistoryMapper;
import com.xue.aicode.mapper.ChatMapper;
import com.xue.aicode.model.enums.MessageTypeEnum;
import com.xue.aicode.service.ChatHistoryService;
import com.xue.aicode.service.AiCodeGenAppNameService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 对话历史 服务层实现。
 *
 * @author xuehw
 * @since 2025-08-27
 */
@Slf4j
@Service
public class ChatHistoryServiceImpl extends ServiceImpl<ChatHistoryMapper, ChatHistory> implements ChatHistoryService {

    @Resource
    private ChatMapper chatMapper;

    @Resource
    @Lazy
    private AiCodeGenAppNameService aiCodeGenAppNameService;

    @Override
    public Long createChat(Long userId) {
        if (userId == null || userId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户ID不能为空");
        }
        Chat chat = Chat.builder()
                .userId(userId)
                .title("")
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .editTime(LocalDateTime.now())
                .build();
        chatMapper.insertSelective(chat);
        return chat.getId();
    }

    @Override
    public boolean deleteChat(Long chatId, Long userId) {
        if (chatId == null || chatId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        // 只删除当前用户自己的对话
        QueryWrapper wrapper = QueryWrapper.create()
                .eq("id", chatId)
                .eq("userId", userId);
        return chatMapper.deleteByQuery(wrapper) > 0;
    }

    @Override
    public List<com.xue.aicode.model.vo.chat.ChatListItemVO> listUserChats(Long userId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .select("id as chatId, title, editTime")
                .from(Chat.class)
                .eq("userId", userId)
                .orderBy("editTime", false);
        return chatMapper.selectListByQueryAs(wrapper, com.xue.aicode.model.vo.chat.ChatListItemVO.class);
    }

    @Override
    public Page<ChatHistory> pageChatMessages(Long chatId, int pageNumber, int pageSize, Long userId) {
        log.info("开始查询对话历史 chatId={}, pageNumber={}, pageSize={}, userId={}", chatId, pageNumber, pageSize, userId);
        
        if (chatId == null || chatId <= 0) {
            log.warn("对话ID无效 chatId={}", chatId);
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "对话ID不能为空");
        }
        
        if (userId == null || userId <= 0) {
            log.warn("用户ID无效 userId={}", userId);
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户ID不能为空");
        }
        
        // 校验对话归属
        Chat chat = chatMapper.selectOneById(chatId);
        if (chat == null) {
            log.warn("对话不存在 chatId={}", chatId);
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "对话不存在");
        }
        
        if (!chat.getUserId().equals(userId)) {
            log.warn("用户无权限访问对话 chatId={}, chatUserId={}, requestUserId={}", chatId, chat.getUserId(), userId);
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无权限访问此对话");
        }
        
        // 构建查询条件
        QueryWrapper wrapper = QueryWrapper.create()
                .eq("chatId", chatId)
                .orderBy("createTime", false); // 按创建时间倒序，最新的消息在前面
        
        log.info("查询条件: chatId={}, 排序: createTime DESC", chatId);
        
        Page<ChatHistory> result = this.page(Page.of(pageNumber, pageSize), wrapper);
        
        log.info("查询结果: 总数={}, 当前页={}, 页大小={}, 记录数={}", 
                result.getTotalRow(), result.getPageNumber(), result.getPageSize(), result.getRecords().size());
        
        return result;
    }

    @Override
    public long saveUserMessage(Long chatId, String message, Long userId) {
        return saveMessage(chatId, message, MessageTypeEnum.USER.getValue(), userId);
    }

    @Override
    public long saveAiMessage(Long chatId, String message, Long userId) {
        return saveMessage(chatId, message, MessageTypeEnum.AI.getValue(), userId);
    }

    @Override
    public long saveErrorMessage(Long chatId, String message, Long userId) {
        return saveMessage(chatId, message, MessageTypeEnum.ERROR.getValue(), userId);
    }

    private long saveMessage(Long chatId, String message, String messageType, Long userId) {
        if (chatId == null || chatId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "对话ID不能为空");
        }
        if (StrUtil.isBlank(message)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "消息内容不能为空");
        }
        if (userId == null || userId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户ID不能为空");
        }
        Chat chat = chatMapper.selectOneById(chatId);
        if (chat == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "对话不存在");
        }
        ChatHistory history = ChatHistory.builder()
                .chatId(chatId)
                .message(message)
                .messageType(messageType)
                .userId(userId)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        boolean result = this.save(history);
        if (!result) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "保存消息失败");
        }
        // 更新对话最近编辑时间
        Chat update = new Chat();
        update.setId(chatId);
        update.setEditTime(LocalDateTime.now());
        chatMapper.update(update);
        return history.getId();
    }

    @Override
    public java.util.concurrent.CompletableFuture<String> updateChatTitleAsync(Long chatId, String userFirstMessage, Long userId) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String prompt = "请用不超过12个字生成一个对话标题，概括：" + userFirstMessage;
                String title = aiCodeGenAppNameService.generateNameByPrompt(prompt);
                if (StrUtil.isNotBlank(title)) {
                    Chat update = new Chat();
                    update.setId(chatId);
                    update.setTitle(title.trim());
                    update.setUpdateTime(LocalDateTime.now());
                    chatMapper.update(update);
                    log.info("更新对话标题成功 chatId={}, title={}", chatId, title);
                    return title.trim();
                }
            } catch (Exception e) {
                log.warn("生成对话标题失败 chatId={}, error={}", chatId, e.getMessage());
            }
            return "";
        });
    }
}
