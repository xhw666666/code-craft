package com.xue.aicode.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.service.IService;
import com.xue.aicode.entity.ChatHistory;
import com.xue.aicode.entity.chat.Chat;
import com.xue.aicode.model.dto.chat.ChatMessageRequest;
import com.xue.aicode.model.vo.chat.ChatListItemVO;
import com.xue.aicode.model.vo.chat.ChatMessagePageVO;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 对话历史 服务层。
 *
 * @author xuehw
 * @since 2025-08-27
 */
public interface ChatHistoryService extends IService<ChatHistory> {

    Long createChat(Long userId);

    boolean deleteChat(Long chatId, Long userId);

    List<ChatListItemVO> listUserChats(Long userId);

    Page<ChatHistory> pageChatMessages(Long chatId, int pageNumber, int pageSize, Long userId);

    long saveUserMessage(Long chatId, String message, Long userId);

    long saveAiMessage(Long chatId, String message, Long userId);

    long saveErrorMessage(Long chatId, String message, Long userId);

    CompletableFuture<String> updateChatTitleAsync(Long chatId, String userFirstMessage, Long userId);
}
