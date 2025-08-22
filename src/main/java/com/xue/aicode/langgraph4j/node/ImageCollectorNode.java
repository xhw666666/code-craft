package com.xue.aicode.langgraph4j.node;

import com.xue.aicode.langgraph4j.workflow.ImageCategoryEnum;
import com.xue.aicode.langgraph4j.workflow.ImageResource;
import com.xue.aicode.langgraph4j.workflow.WorkflowContext;
import lombok.extern.slf4j.Slf4j;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.bsc.langgraph4j.prebuilt.MessagesState;

import java.util.Arrays;
import java.util.List;

/**
 * @author xuehw
 * @version 1.0
 * @date 2025-08-22 09:24
 * @description :
 */
@Slf4j
public class ImageCollectorNode {
    public static AsyncNodeAction<MessagesState<String>>create(){
        return AsyncNodeAction.node_async(state -> {
            WorkflowContext context = WorkflowContext.getContext(state);
            log.info("执行节点：图片收集");
            List<ImageResource> imageResourceList = Arrays.asList(
                    ImageResource
                    .builder()
                    .category(ImageCategoryEnum.CONTENT)
                    .description("图片描述1")
                    .url("https://example.com/image1.jpg")
                    .build(),
                    ImageResource
                    .builder()
                    .category(ImageCategoryEnum.LOGO)
                    .description("图片描述2")
                    .url("https://example.com/image2.jpg")
                    .build());
            context.setCurrentStep("ImageCollectorNode");
            context.setImageList(imageResourceList);
            log.info("图片列表：{}", imageResourceList);
            return WorkflowContext.saveContext(context);
        });
    }
}
