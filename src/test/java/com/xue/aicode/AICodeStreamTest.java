package com.xue.aicode;

import com.xue.aicode.core.AiCodeGeneratorFacade;
import com.xue.aicode.model.enums.CodeGenTypeEnum;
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
        Long appId = 1L;
        Flux<String> codeStream = aiCodeGeneratorFacade.generateAndSaveCodeStream("企业打卡网站", CodeGenTypeEnum.MULTI_FILE,appId);
        // 阻塞等待所有数据收集完成
        List<String> result = codeStream.collectList().block();
    }
    @Test
    public void testGenerateStreamFile(){
        Long appId = 2L;
        Flux<String> codeStream = aiCodeGeneratorFacade.generateAndSaveCodeStream("企业打卡网站", CodeGenTypeEnum.HTML,appId);
        // 阻塞等待所有数据收集完成
        List<String> result = codeStream.collectList().block();
    }
}
