package com.xue.aicode.service;

import com.xue.aicode.model.enums.CodeGenTypeEnum;
import dev.langchain4j.service.SystemMessage;

/**
 * AI代码生成类型智能路由服务
 * 使用结构化输出直接返回枚举类型
 */
public interface AiCodeGenAppNameService {

    /**
     * 根据用户需求智能选择代码生成类型
     *
     * @param prompt 用户输入的需求描述
     * @return 推荐的代码生成类型
     */
    @SystemMessage("输入的提示词为应用的初始提示词，你需要根据提示词，生成一个概括性的名称,要求：仅仅返回一个你认为最合适的名称，不要返回其他的内容。")
    String generateNameByPrompt(String  prompt);

}
