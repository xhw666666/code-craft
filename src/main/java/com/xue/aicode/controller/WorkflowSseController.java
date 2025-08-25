package com.xue.aicode.controller;
import com.xue.aicode.langgraph4j.model.WorkflowContext;
import com.xue.aicode.langgraph4j.workflow.CodeGenWorkflow;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 工作流 SSE 控制器
 *
 * @author xuehw
 * @version 1.0
 * @date 2025-08-23 15:37
 * @description :演示 LangGraph4j 工作流的流式输出功能
 */
@RestController
@RequestMapping("/workflow")
@Slf4j
public class WorkflowSseController {

    @Resource
    CodeGenWorkflow codeGenWorkflow;
    
    /**
     * 测试连接接口
     */
    @GetMapping("/test-connection")
    public Map<String, Object> testConnection() {
        log.info("收到连接测试请求");
        
        Map<String, Object> result = new HashMap<>();
        result.put("status", "success");
        result.put("message", "后端服务连接正常");
        result.put("timestamp", LocalDateTime.now().toString());
        result.put("service", "WorkflowSseController");
        result.put("endpoints", Map.of(
            "sync", "/api/workflow/execute",
            "sse", "/api/workflow/execute-flux",
            "test", "/api/workflow/test-connection"
        ));
        
        return result;
    }
    
    /**
     * 同步执行工作流
     */
    @PostMapping("/execute")
    public WorkflowContext executeWorkflow(@RequestParam String prompt) {
        log.info("收到同步工作流执行请求: {}", prompt);
        return codeGenWorkflow.executeWorkflow(prompt);
    }

    /**
     * Flux 流式执行工作流
     */
    @GetMapping(value = "/execute-flux", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> executeWorkflowWithFlux(@RequestParam String prompt) {
        log.info("收到 Flux 工作流执行请求: {}", prompt);
        return codeGenWorkflow.executeWorkflowWithFlux(prompt);
    }
}
