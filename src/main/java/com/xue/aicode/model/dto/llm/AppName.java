package com.xue.aicode.model.dto.llm;

import dev.langchain4j.model.output.structured.Description;
import lombok.Data;

/**
 * @author xuehw
 * @version 1.0
 * @date 2025-08-19 11:48
 * @description :
 */
@Data
@Description("生成提示词的总结名称")
public class AppName {
    @Description("名称")
    String appName;
}
