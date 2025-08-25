package com.xue.aicode.config.aiServiceFactory;

import com.xue.aicode.service.AiCodeGenAppNameService;
import com.xue.aicode.service.AiCodeGenTypeRoutingService;
import com.xue.aicode.utils.SpringContextUtil;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author xuehw
 * @version 1.0
 * @date 2025-08-24 18:22
 * @description :
 */
@Slf4j
@Configuration
public class AICodeGenAppNameServiceFactory {

    /**
     * 创建AI代码生成类型路由服务实例
     */
    @Bean
    public AiCodeGenAppNameService aiCodeGenAppNameService() {
        OpenAiChatModel appNameGenPrototype = SpringContextUtil.getBean("appNameGenPrototype", OpenAiChatModel.class);
        return AiServices.builder(AiCodeGenAppNameService.class)
                .chatModel(appNameGenPrototype)
                .build();
    }
}
