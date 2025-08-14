package com.xue.aicode.controller;

import com.xue.aicode.annotation.LogOperation;
import com.xue.aicode.annotation.RateLimit;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试控制器
 * 用于演示自定义注解的使用
 */
@RestController
@RequestMapping("/api/test")
public class TestController {

    /**
     * 测试方法1：基本使用
     */
    @GetMapping("/hello")
    @LogOperation(value = "获取问候信息", type = "查询")
    public Map<String, Object> hello(@RequestParam(defaultValue = "World") String name) {
        Map<String, Object> result = new HashMap<>();
        result.put("message", "Hello, " + name + "!");
        result.put("timestamp", System.currentTimeMillis());
        return result;
    }

    /**
     * 测试方法2：记录参数和结果
     */
    @PostMapping("/user")
    @LogOperation(value = "创建用户", type = "新增", logParams = true, logResult = true)
    public Map<String, Object> createUser(@RequestBody Map<String, Object> userInfo) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("userId", "USER_" + System.currentTimeMillis());
        result.put("userInfo", userInfo);
        return result;
    }

    /**
     * 测试方法3：异常情况
     */
    @GetMapping("/error")
    @LogOperation(value = "测试异常", type = "测试")
    public Map<String, Object> testError(@RequestParam(defaultValue = "false") boolean throwError) {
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
    @PostMapping("/complex")
    @LogOperation(value = "复杂操作", type = "处理")
    public Map<String, Object> complexOperation(
            @RequestParam String action,
            @RequestParam(required = false) String param1,
            @RequestParam(required = false) String param2,
            @RequestBody(required = false) Map<String, Object> body) {
        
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
