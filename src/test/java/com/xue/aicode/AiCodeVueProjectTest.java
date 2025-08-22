package com.xue.aicode;

import com.xue.aicode.core.AiCodeGeneratorFacade;
import com.xue.aicode.model.enums.CodeGenTypeEnum;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * @author xuehw
 * @version 1.0
 * @date 2025-08-20 09:53
 * @description :
 */
@SpringBootTest
public class AiCodeVueProjectTest {

    @Resource
    AiCodeGeneratorFacade aiCodeGeneratorFacade;
    @Test
    void generateVueProjectCodeStream() {
        Flux<String> codeStream = aiCodeGeneratorFacade.generateAndSaveCodeStream(
                "简单的任务记录网站",
                CodeGenTypeEnum.VUE_PROJECT, 0L);
        // 阻塞等待所有数据收集完成
        List<String> result = codeStream.collectList().block();
        // 验证结果
        Assertions.assertNotNull(result);
        String completeContent = String.join("", result);
        Assertions.assertNotNull(completeContent);
    }

}
