package com.xue.aicode.model.enums;

import cn.hutool.core.util.ObjUtil;
import lombok.Getter;

/**
 * @author xuehw
 * @version 1.0
 * @date 2025-08-17 16:36
 * @description :
 */
@Getter
public enum CodeGenTypeEnum {

    HTML("原生HTML模式", "html"),
    MULTI_FILE("原生多文件模式", "multi_file"),
    CHAT_GEN("聊天模式", "chat"),
    VUE_PROJECT("Vue 工程模式", "vue_project");

    private final String text;
    private final String value;

    CodeGenTypeEnum(String text, String value) {
        this.text = text;
        this.value = value;
    }

    public static CodeGenTypeEnum getCodeGenTypeEnumByValue(String value){
        if (ObjUtil.isEmpty(value)) {
            return null;
        }
        for (CodeGenTypeEnum codeGenTypeEnum : CodeGenTypeEnum.values()) {
            if (codeGenTypeEnum.value.equals(value)) {
                return codeGenTypeEnum;
            }
        }
        return null;
    }
}
