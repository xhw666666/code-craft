package com.xue.aicode.aspect;

import com.xue.aicode.annotation.LogOperation;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 操作日志切面
 * 处理@LogOperation注解的逻辑
 */
@Aspect
@Component
@Slf4j
public class LogOperationAspect {

    /**
     * 环绕通知，处理带有@LogOperation注解的方法
     */
    @Around("@annotation(com.xue.aicode.annotation.LogOperation)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        // 获取方法签名
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        
        // 获取注解信息
        LogOperation logOperation = method.getAnnotation(LogOperation.class);
        
        // 获取请求信息
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String ip = "unknown";
        String userAgent = "unknown";
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            ip = getClientIp(request);
            userAgent = request.getHeader("User-Agent");
        }
        
        // 记录方法开始日志
        logMethodStart(logOperation, method, joinPoint, ip, userAgent);
        
        Object result = null;
        try {
            // 执行原方法
            result = joinPoint.proceed();
            
            // 记录方法成功日志
            long endTime = System.currentTimeMillis();
            logMethodSuccess(logOperation, method, result, startTime, endTime);
            
        } catch (Exception e) {
            // 记录方法异常日志
            long endTime = System.currentTimeMillis();
            logMethodError(logOperation, method, e, startTime, endTime);
            throw e;
        }
        
        return result;
    }
    
    /**
     * 记录方法开始日志
     */
    private void logMethodStart(LogOperation logOperation, Method method, ProceedingJoinPoint joinPoint, 
                               String ip, String userAgent) {
        String operationDesc = logOperation.value();
        String operationType = logOperation.type();
        
        log.info("=== 操作日志开始 ===");
        log.info("操作描述: {}", operationDesc);
        log.info("操作类型: {}", operationType);
        log.info("方法名称: {}.{}", method.getDeclaringClass().getSimpleName(), method.getName());
        log.info("请求IP: {}", ip);
        log.info("User-Agent: {}", userAgent);
        log.info("执行时间: {}", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        
        // 记录请求参数
        if (logOperation.logParams()) {
            Object[] args = joinPoint.getArgs();
            String[] paramNames = ((MethodSignature) joinPoint.getSignature()).getParameterNames();
            log.info("请求参数:");
            for (int i = 0; i < args.length; i++) {
                log.info("  {}: {}", paramNames[i], args[i]);
            }
        }
    }
    
    /**
     * 记录方法成功日志
     */
    private void logMethodSuccess(LogOperation logOperation, Method method, Object result, 
                                 long startTime, long endTime) {
        long duration = endTime - startTime;
        
        log.info("=== 操作日志成功 ===");
        log.info("方法名称: {}.{}", method.getDeclaringClass().getSimpleName(), method.getName());
        log.info("执行耗时: {}ms", duration);
        
        // 记录响应结果
        if (logOperation.logResult()) {
            log.info("响应结果: {}", result);
        }
        
        log.info("=== 操作日志结束 ===");
    }
    
    /**
     * 记录方法异常日志
     */
    private void logMethodError(LogOperation logOperation, Method method, Exception e, 
                               long startTime, long endTime) {
        long duration = endTime - startTime;
        
        log.error("=== 操作日志异常 ===");
        log.error("方法名称: {}.{}", method.getDeclaringClass().getSimpleName(), method.getName());
        log.error("执行耗时: {}ms", duration);
        log.error("异常信息: {}", e.getMessage());
        log.error("异常堆栈:", e);
        log.error("=== 操作日志结束 ===");
    }
    
    /**
     * 获取客户端IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
