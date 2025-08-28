package com.xue.aicode.model.dto.app;

import lombok.Data;

import java.io.Serializable;

/**
 * 对话历史添加请求
 *
 * @author xuehw
 * @version 1.0
 * @date 2025-08-19
 */
@Data
public class AppChatHistoryAddRequest implements Serializable {

    /**
     * 消息内容
     */
    private String message;

    /**
     * 消息类型：user/ai/error
     */
    private String messageType;

    /**
     * 应用id
     */
    private Long appId;

    private static final long serialVersionUID = 1L;
}

