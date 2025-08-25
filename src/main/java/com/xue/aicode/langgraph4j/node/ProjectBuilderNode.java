package com.xue.aicode.langgraph4j.node;

import com.xue.aicode.core.projectBuilder.VueProjectBuilder;
import com.xue.aicode.exception.BusinessException;
import com.xue.aicode.exception.ErrorCode;
import com.xue.aicode.langgraph4j.model.WorkflowContext;
import com.xue.aicode.utils.SpringContextUtil;
import lombok.extern.slf4j.Slf4j;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.bsc.langgraph4j.prebuilt.MessagesState;
import org.springframework.stereotype.Component;

import java.io.File;

import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

@Slf4j
@Component
public class ProjectBuilderNode {
    public static AsyncNodeAction<MessagesState<String>> create() {
        return node_async(state -> {
            WorkflowContext context = WorkflowContext.getContext(state);
//            log.info("当前工作流第{}步骤，开始项目构建...", context.getCountStep());
//            context.setCountStep(context.getCountStep() + 1);
            //获取生成的代码目录
            String generatedCodeDir = context.getGeneratedCodeDir();
            String buildResultDir;
            log.info("开始 Vue 项目构建");
            VueProjectBuilder projectBuilder = SpringContextUtil.getBean(VueProjectBuilder.class);
            boolean isBuild = projectBuilder.buildProject(generatedCodeDir);
            if(!isBuild){
                log.error("Vue 项目构建失败");
                throw new BusinessException(ErrorCode.SYSTEM_ERROR,"Vue 项目构建失败");
            }else {
                buildResultDir = generatedCodeDir + File.separator + "dist";
            }
            // 更新状态
            context.setCurrentStep("项目构建");
            context.setBuildResultDir(buildResultDir);
            log.info("项目构建完成，结果目录: {}", buildResultDir);
            return WorkflowContext.saveContext(context);
        });
    }
}
