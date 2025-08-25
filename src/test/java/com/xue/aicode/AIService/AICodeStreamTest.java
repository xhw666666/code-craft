package com.xue.aicode.AIService;

import cn.hutool.core.util.RandomUtil;
import com.xue.aicode.config.aiServiceFactory.AiCodeGeneratorServiceFactory;
import com.xue.aicode.core.AiCodeGeneratorFacade;
import com.xue.aicode.model.enums.CodeGenTypeEnum;
import com.xue.aicode.service.AiCodeGeneratorService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * @author xuehw
 * @version 1.0
 * @date 2025-08-17 21:54
 * @description :
 */
@Slf4j
@SpringBootTest
public class AICodeStreamTest {
    @Resource
    AiCodeGeneratorFacade aiCodeGeneratorFacade;

    @Resource
    AiCodeGeneratorServiceFactory codeGeneratorServiceFactory;
//    @Test
//    public void testGenerateAndSaveCodeStream() {
//        Flux<String> codeStream  = aiCodeGeneratorFacade.generateAndSaveCodeStream("企业打卡网站", CodeGenTypeEnum.MULTI_FILE);
//        // 阻塞等待所有数据收集完成
//        List<String> result = codeStream.collectList().block();
//        // 验证结果
//        Assertions.assertNotNull(result);
//        String completeContent = String.join("", result);
//        Assertions.assertNotNull(completeContent);
//    }
    @Test
    public void testGenerateStreamMultiFile(){
        long appId = RandomUtil.randomLong();
        AiCodeGeneratorService aiCodeGeneratorService = codeGeneratorServiceFactory.getAiCodeGeneratorService(appId, CodeGenTypeEnum.MULTI_FILE);
        Flux<String> codeStream = aiCodeGeneratorFacade.generateAndSaveCodeStream(aiCodeGeneratorService,"企业打卡网站", CodeGenTypeEnum.MULTI_FILE,appId);
        // 阻塞等待所有数据收集完成
        List<String> result = codeStream.collectList().block();
    }
    @Test
    public void testGenerateStreamFile(){
        long appId = RandomUtil.randomLong();
        AiCodeGeneratorService aiCodeGeneratorService = codeGeneratorServiceFactory.getAiCodeGeneratorService(appId, CodeGenTypeEnum.MULTI_FILE);
        Flux<String> codeStream = aiCodeGeneratorFacade.generateAndSaveCodeStream(aiCodeGeneratorService,"企业打卡网站", CodeGenTypeEnum.HTML,appId);
        // 阻塞等待所有数据收集完成
        List<String> result = codeStream.collectList().block();
    }
}
