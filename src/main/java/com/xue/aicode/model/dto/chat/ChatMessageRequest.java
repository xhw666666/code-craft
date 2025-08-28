package com.xue.aicode.model.dto.chat;

import lombok.Data;

import java.io.Serializable;

/**
 * 发送消息请求
 *
 * @author xuehw
 * @since 2025-08-27
 */
@Data
public class ChatMessageRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 对话ID（可选，如果不提供则创建新对话）
     */
    private String chatId;

    /**
     * 用户消息内容
     */
    private String message;

//    /**
//     * 应用ID（可选，用于app对话）
//     */
//    private Long appId;

}
