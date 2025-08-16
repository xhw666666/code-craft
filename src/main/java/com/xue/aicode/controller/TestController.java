package com.xue.aicode.controller;

import com.xue.aicode.annotation.LogOperation;
import com.xue.aicode.annotation.RateLimit;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试控制器
 * 用于演示自定义注解的使用
 */
@Tag(name = "测试接口", description = "用于测试各种功能的接口")
@RestController
@RequestMapping("/api/test")
public class TestController {

    /**
     * 测试方法1：基本使用
     */
    @Operation(summary = "问候接口", description = "返回问候信息，支持自定义名称")
    @ApiResponse(responseCode = "200", description = "问候成功")
    @GetMapping("/hello")
    @LogOperation(value = "获取问候信息", type = "查询")
    public Map<String, Object> hello(@Parameter(description = "问候对象名称", example = "World") @RequestParam(defaultValue = "World") String name) {
        Map<String, Object> result = new HashMap<>();
        result.put("message", "Hello, " + name + "!");
        result.put("timestamp", System.currentTimeMillis());
        return result;
    }

    /**
     * 测试方法2：记录参数和结果
     */
    @Operation(summary = "创建测试用户", description = "创建测试用户，记录操作日志")
    @ApiResponse(responseCode = "200", description = "创建成功")
    @PostMapping("/user")
    @LogOperation(value = "创建用户", type = "新增", logParams = true, logResult = true)
    public Map<String, Object> createUser(@Parameter(description = "用户信息") @RequestBody Map<String, Object> userInfo) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("userId", "USER_" + System.currentTimeMillis());
        result.put("userInfo", userInfo);
        return result;
    }

    /**
     * 测试方法3：异常情况
     */
    @Operation(summary = "异常测试", description = "测试异常处理机制")
    @ApiResponse(responseCode = "200", description = "测试完成")
    @GetMapping("/error")
    @LogOperation(value = "测试异常", type = "测试")
    public Map<String, Object> testError(@Parameter(description = "是否抛出异常", example = "false") @RequestParam(defaultValue = "false") boolean throwError) {
        if (throwError) {
            throw new RuntimeException("这是一个测试异常");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("message", "没有异常发生");
        return result;
    }

    /**
     * 测试方法4：复杂参数
     */
    @Operation(summary = "复杂操作测试", description = "测试复杂参数处理")
    @ApiResponse(responseCode = "200", description = "操作完成")
    @PostMapping("/complex")
    @LogOperation(value = "复杂操作", type = "处理")
    public Map<String, Object> complexOperation(
            @Parameter(description = "操作类型", example = "create") @RequestParam String action,
            @Parameter(description = "参数1") @RequestParam(required = false) String param1,
            @Parameter(description = "参数2") @RequestParam(required = false) String param2,
            @Parameter(description = "请求体数据") @RequestBody(required = false) Map<String, Object> body) {
        
        Map<String, Object> result = new HashMap<>();
        result.put("action", action);
        result.put("param1", param1);
        result.put("param2", param2);
        result.put("body", body);
        result.put("processed", true);
        
        return result;
    }

    /**
     * 测试方法5：限流功能
     */
    @Operation(summary = "限流测试", description = "测试接口限流功能，10秒内最多调用3次")
    @ApiResponse(responseCode = "200", description = "测试成功")
    @GetMapping("/rate-limit")
    @LogOperation(value = "限流测试", type = "测试")
    @RateLimit(count = 3, time = 10, timeUnit = java.util.concurrent.TimeUnit.SECONDS, message = "10秒内只能调用3次")
    public Map<String, Object> rateLimitTest() {
        Map<String, Object> result = new HashMap<>();
        result.put("message", "限流测试成功");
        result.put("timestamp", System.currentTimeMillis());
        return result;
    }
}
