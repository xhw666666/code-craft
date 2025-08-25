package com.xue.aicode.AIService;

import com.xue.aicode.core.AiCodeGeneratorFacade;
import com.xue.aicode.core.CodeFileSaver;
import com.xue.aicode.model.dto.llm.HtmlCodeResult;
import com.xue.aicode.model.dto.llm.MultiFileCodeResult;
import com.xue.aicode.model.enums.CodeGenTypeEnum;
import com.xue.aicode.service.AiCodeGeneratorService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.File;
import java.util.UUID;

@Slf4j
@SpringBootTest
class AiCodeApplicationTests {


    @Resource
    AiCodeGeneratorService aiCodeGeneratorService;
    @Test
    void generateHtmlCode() {
        HtmlCodeResult htmlCodeResult = aiCodeGeneratorService.generateHtmlCode("生成一个个人博客html页面");
        String s = htmlCodeResult.getHtmlCode();
        CodeFileSaver.saveHtmlCodeResult(htmlCodeResult);
        log.info(s);
    }

    @Test
    void generateMultiFileCode() {
        String prompt = """
                请创建一个具有沉浸式 3D 效果的照片墙网页，要求如下：
                技术实现：使用 HTML、CSS（结合 Tailwind CSS v3）和 JavaScript，通过 CSS 3D 变换或 Three.js 实现真实的 3D 空间效果
                视觉效果：
                照片以网格或不规则排列方式悬浮在 3D 空间中
                实现透视效果，远处照片更小更模糊，近处照片更大更清晰
                支持照片墙旋转、倾斜等 3D 变换效果
                加入适当的阴影和深度感增强立体感
                交互功能：
                鼠标拖动可控制照片墙旋转角度
                鼠标滚轮可实现缩放效果
                悬停在单张照片上时轻微放大并显示照片信息
                点击照片可查看大图详情
                响应式设计：在不同设备上都能保持良好的 3D 效果和交互体验
                动画效果：加入平滑的过渡动画，包括加载时的入场动画、旋转时的惯性动画
                可定制性：提供简单的方式更换照片源和调整 3D 效果参数
                """;
        MultiFileCodeResult multiFileCode = aiCodeGeneratorService.generateMultiFileCode(prompt);
        CodeFileSaver.saveMultiFileCodeResult(multiFileCode);
        Assertions.assertNotNull(multiFileCode);
    }

    @Resource
    private AiCodeGeneratorFacade aiCodeGeneratorFacade;

    @Test
    void generateAndSaveCode() {
        Long appId = Long.parseLong(UUID.randomUUID().toString());
        File file = aiCodeGeneratorFacade.generateAndSaveCode("任务记录网站", CodeGenTypeEnum.MULTI_FILE,appId);
        Assertions.assertNotNull(file);
    }

}
