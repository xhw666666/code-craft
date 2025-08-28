package com.xue.aicode.model.dto.app;

import com.xue.aicode.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 对话历史查询请求
 *
 * @author xuehw
 * @version 1.0
 * @date 2025-08-19
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AppChatHistoryQueryRequest extends PageRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 应用id
     */
    private Long appId;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 消息类型：user/ai/error
     */
    private String messageType;

    /**
     * 消息内容（模糊查询）
     */
    private String message;

    /**
     * 游标查询：上次查询的最后一条记录的创建时间
     */
    private LocalDateTime lastCreateTime;
    
    private static final long serialVersionUID = 1L;
}

