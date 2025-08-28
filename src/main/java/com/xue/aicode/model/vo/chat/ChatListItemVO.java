package com.xue.aicode.model.vo.chat;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 对话摘要 VO：用于对话列表展示
 */
@Data
public class ChatListItemVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long chatId;

    private String title;

    private LocalDateTime editTime;
}






