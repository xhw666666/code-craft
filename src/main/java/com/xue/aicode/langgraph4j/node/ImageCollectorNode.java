package com.xue.aicode.langgraph4j.node;

import com.xue.aicode.langgraph4j.model.ImageCollectionPlan;
import com.xue.aicode.langgraph4j.model.ImageResource;
import com.xue.aicode.langgraph4j.model.WorkflowContext;
import com.xue.aicode.service.ImageCollectionPlanService;
import com.xue.aicode.service.ImageCollectionService;
import com.xue.aicode.tools.ImageSearchTool;
import com.xue.aicode.tools.LogoGeneratorTool;
import com.xue.aicode.tools.MermaidDiagramTool;
import com.xue.aicode.tools.UndrawIllustrationTool;
import com.xue.aicode.utils.SpringContextUtil;
import lombok.extern.slf4j.Slf4j;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.bsc.langgraph4j.prebuilt.MessagesState;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

/**
 * 图片收集节点
 * 使用AI进行工具调用，收集不同类型的图片
 */
@Slf4j
@Component
public class ImageCollectorNode {

    public static AsyncNodeAction<MessagesState<String>> create() {
        return node_async(state -> {
            WorkflowContext context = WorkflowContext.getContext(state);
            String originalPrompt = context.getOriginalPrompt();
            List<ImageResource> collectedImages = new ArrayList<>();
            try {
//                log.info("当前工作流第{}步骤，开始图片收集...", context.getCountStep());
//                context.setCountStep(context.getCountStep() + 1);
                // 获取AI图片收集服务
                ImageCollectionPlanService imageCollectionPlanService = SpringContextUtil.getBean(ImageCollectionPlanService.class);
                //执行图片收集计划
                ImageCollectionPlan imageCollectionPlan = imageCollectionPlanService.planImageCollection(originalPrompt);
                log.info("开始并发执行图片收集...");
                // 并发执行图片搜索任务
                ArrayList<CompletableFuture<List<ImageResource>>> futures = new ArrayList<>();
                if(imageCollectionPlan.getContentImageTasks() != null){
                    ImageSearchTool imageSearchTool = SpringContextUtil.getBean(ImageSearchTool.class);
                    for (ImageCollectionPlan.ImageSearchTask contentImageTask : imageCollectionPlan.getContentImageTasks()) {
                        futures.add(CompletableFuture.supplyAsync(() -> imageSearchTool.searchContentImages(contentImageTask.query())));
                    }
                }
                // 并发执行插画搜索任务
                if(imageCollectionPlan.getIllustrationTasks() != null){
                    UndrawIllustrationTool undrawIllustrationTool = SpringContextUtil.getBean(UndrawIllustrationTool.class);
                    for (ImageCollectionPlan.IllustrationTask illustrationTask : imageCollectionPlan.getIllustrationTasks()) {
                        futures.add(CompletableFuture.supplyAsync(() -> undrawIllustrationTool.searchIllustrations(illustrationTask.query())));
                    }
                }
                // 并发执行架构图搜索任务
                if(imageCollectionPlan.getDiagramTasks() != null){
                    MermaidDiagramTool mermaidDiagramTool = SpringContextUtil.getBean(MermaidDiagramTool.class);
                    for (ImageCollectionPlan.DiagramTask diagramTask : imageCollectionPlan.getDiagramTasks()) {
                        futures.add(CompletableFuture.supplyAsync(() -> mermaidDiagramTool.generateMermaidDiagram(diagramTask.mermaidCode(), diagramTask.description())));
                    }
                }
                // 并发执行LOGO搜索任务
                if(imageCollectionPlan.getLogoTasks()!= null){
                    LogoGeneratorTool logoGeneratorTool = SpringContextUtil.getBean(LogoGeneratorTool.class);
                    for (ImageCollectionPlan.LogoTask logoTask : imageCollectionPlan.getLogoTasks()) {
                        futures.add(CompletableFuture.supplyAsync(() -> logoGeneratorTool.generateLogos(logoTask.description())));
                    }
                }
                //等待所有的并发任务执行完成
                CompletableFuture<Void> allTasks = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
                allTasks.join();
                //获取各个部分的执行结果
                for (CompletableFuture<List<ImageResource>> future : futures) {
                    List<ImageResource> imageResources = future.get();
                    if(imageResources != null){
                        collectedImages.addAll(imageResources);
                    }
                }
                log.info("并发图片收集完成，共收集到 {} 张图片", collectedImages.size());
            } catch (Exception e) {
                log.error("图片收集失败: {}", e.getMessage(), e);
            }
            // 更新状态
            context.setCurrentStep("图片收集");
            context.setImageList(collectedImages);
            return WorkflowContext.saveContext(context);
        });
    }
}
