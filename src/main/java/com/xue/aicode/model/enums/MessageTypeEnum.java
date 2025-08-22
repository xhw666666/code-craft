package com.xue.aicode.model.enums;

import cn.hutool.core.util.ObjUtil;
import lombok.Getter;

/**
 * 消息类型枚举
 *
 * @author xuehw
 * @version 1.0
 * @date 2025-08-19
 * @description : 定义对话消息的类型
 */
@Getter
public enum MessageTypeEnum {
    USER("用户消息", "user"),
    AI("AI消息", "ai"),
    ERROR("错误消息", "error");

    private final String text;
    private final String value;

    MessageTypeEnum(String text, String value) {
        this.text = text;
        this.value = value;
    }

    public static MessageTypeEnum getEnumByValue(String value) {
        if (ObjUtil.isEmpty(value)) {
            return null;
        }
        for (MessageTypeEnum messageTypeEnum : MessageTypeEnum.values()) {
            if (messageTypeEnum.value.equals(value)) {
                return messageTypeEnum;
            }
        }
        return null;
    }
}

