package com.xue.aicode;

import com.mybatisflex.core.paginate.Page;
import com.xue.aicode.entity.ChatHistory;
import com.xue.aicode.model.dto.chat.ChatHistoryQueryRequest;
import com.xue.aicode.model.enums.MessageTypeEnum;
import com.xue.aicode.model.vo.ChatHistoryVO;
import com.xue.aicode.service.ChatHistoryService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import jakarta.annotation.Resource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ChatHistory 模块测试
 *
 * @author xuehw
 * @since 2025-08-19
 */
@SpringBootTest
public class ChatHistoryTest {

    @Resource
    private ChatHistoryService chatHistoryService;

    @Test
    public void testMessageTypeEnum() {
        // 测试消息类型枚举
        MessageTypeEnum userType = MessageTypeEnum.getEnumByValue("user");
        assertNotNull(userType);
        assertEquals("用户消息", userType.getText());
        assertEquals("user", userType.getValue());

        MessageTypeEnum aiType = MessageTypeEnum.getEnumByValue("ai");
        assertNotNull(aiType);
        assertEquals("AI消息", aiType.getText());
        assertEquals("ai", aiType.getValue());

        MessageTypeEnum errorType = MessageTypeEnum.getEnumByValue("error");
        assertNotNull(errorType);
        assertEquals("错误消息", errorType.getText());
        assertEquals("error", errorType.getValue());

        // 测试无效值
        MessageTypeEnum invalidType = MessageTypeEnum.getEnumByValue("invalid");
        assertNull(invalidType);
    }

    @Test
    public void testSaveMessage() {
        // 测试保存用户消息
        Long appId = 1L;
        Long userId = 1L;
        String userMessage = "测试用户消息";
        
        long userMessageId = chatHistoryService.saveUserMessage(appId, userMessage, userId);
        assertTrue(userMessageId > 0);

        // 测试保存AI消息
        String aiMessage = "测试AI回复消息";
        long aiMessageId = chatHistoryService.saveAiMessage(appId, aiMessage, userId);
        assertTrue(aiMessageId > 0);

        // 测试保存错误消息
        String errorMessage = "测试错误消息";
        long errorMessageId = chatHistoryService.saveErrorMessage(appId, errorMessage, userId);
        assertTrue(errorMessageId > 0);
    }

    @Test
    public void testQueryWrapper() {
        // 测试查询包装器
        ChatHistoryQueryRequest queryRequest = new ChatHistoryQueryRequest();
        queryRequest.setAppId(1L);
        queryRequest.setMessageType("user");
        queryRequest.setPageNum(1);
        queryRequest.setPageSize(10);

        // 这里只是测试查询包装器是否能正常创建，不执行实际查询
        assertNotNull(chatHistoryService.getQueryWrapper(queryRequest));
    }

    @Test
    public void testGetChatHistoryVO() {
        // 测试获取对话历史VO
        ChatHistory chatHistory = ChatHistory.builder()
                .id(1L)
                .message("测试消息")
                .messageType("user")
                .appId(1L)
                .userId(1L)
                .build();

        ChatHistoryVO chatHistoryVO = chatHistoryService.getChatHistoryVO(chatHistory);
        assertNotNull(chatHistoryVO);
        assertEquals(chatHistory.getId(), chatHistoryVO.getId());
        assertEquals(chatHistory.getMessage(), chatHistoryVO.getMessage());
        assertEquals(chatHistory.getMessageType(), chatHistoryVO.getMessageType());
        assertEquals("用户消息", chatHistoryVO.getMessageTypeText());
    }
}

