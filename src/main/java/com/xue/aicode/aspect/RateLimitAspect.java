package com.xue.aicode.aspect;

import com.xue.aicode.annotation.RateLimit;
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
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 限流切面
 * 处理@RateLimit注解的逻辑
 */
@Aspect
@Component
@Slf4j
public class RateLimitAspect {

    // 使用内存存储限流计数器（生产环境建议使用Redis）
    private final ConcurrentHashMap<String, RateLimitCounter> counters = new ConcurrentHashMap<>();

    /**
     * 环绕通知，处理带有@RateLimit注解的方法
     */
    @Around("@annotation(com.xue.aicode.annotation.RateLimit)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取方法签名
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        
        // 获取注解信息
        RateLimit rateLimit = method.getAnnotation(RateLimit.class);
        
        // 生成限流key
        String key = generateKey(rateLimit, method, joinPoint);
        
        // 检查限流
        if (!checkRateLimit(key, rateLimit)) {
            throw new RuntimeException(rateLimit.message());
        }
        
        // 执行原方法
        return joinPoint.proceed();
    }
    
    /**
     * 生成限流key
     */
    private String generateKey(RateLimit rateLimit, Method method, ProceedingJoinPoint joinPoint) {
        String key = rateLimit.key();
        
        // 如果key为空，使用默认key
        if (key.isEmpty()) {
            key = method.getDeclaringClass().getSimpleName() + ":" + method.getName();
        }
        
        // 获取请求IP作为key的一部分
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String ip = getClientIp(request);
            key = key + ":" + ip;
        }
        
        return key;
    }
    
    /**
     * 检查限流
     */
    private boolean checkRateLimit(String key, RateLimit rateLimit) {
        long currentTime = System.currentTimeMillis();
        long windowTime = rateLimit.timeUnit().toMillis(rateLimit.time());
        
        RateLimitCounter counter = counters.computeIfAbsent(key, k -> new RateLimitCounter());
        
        // 检查是否需要重置计数器
        if (currentTime - counter.getStartTime() > windowTime) {
            counter.reset(currentTime);
        }
        
        // 检查是否超过限制
        if (counter.getCount().get() >= rateLimit.count()) {
            log.warn("限流触发 - Key: {}, 限制: {}/{}", key, rateLimit.count(), rateLimit.timeUnit());
            return false;
        }
        
        // 增加计数
        counter.getCount().incrementAndGet();
        return true;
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
    
    /**
     * 限流计数器内部类
     */
    private static class RateLimitCounter {
        private long startTime;
        private final AtomicInteger count;
        
        public RateLimitCounter() {
            this.startTime = System.currentTimeMillis();
            this.count = new AtomicInteger(0);
        }
        
        public void reset(long newStartTime) {
            this.startTime = newStartTime;
            this.count.set(0);
        }
        
        public long getStartTime() {
            return startTime;
        }
        
        public AtomicInteger getCount() {
            return count;
        }
    }
}
