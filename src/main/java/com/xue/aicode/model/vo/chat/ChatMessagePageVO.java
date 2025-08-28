package com.xue.aicode.model.vo.chat;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 单条消息 VO（分页返回项）
 */
@Data
public class ChatMessagePageVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String message;

    private String messageType; // user / ai / error

    private LocalDateTime createTime;
}






