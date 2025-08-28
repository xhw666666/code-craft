package com.xue.aicode.aspect;

import com.xue.aicode.annotation.RateLimit;
import com.xue.aicode.entity.user.User;
import com.xue.aicode.exception.BusinessException;
import com.xue.aicode.exception.ErrorCode;
import com.xue.aicode.service.UserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.redisson.api.RRateLimiter;
import org.redisson.api.RateIntervalUnit;
import org.redisson.api.RateType;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.time.Duration;

/**
 * 限流切面
 * 处理@RateLimit注解的逻辑
 */
@Aspect
@Component
@Slf4j
public class RateLimitAspect {
    
    @Resource
    private RedissonClient redissonClient;
    
    @Resource
    private UserService userService;
    
    @Before("@annotation(rateLimit)")
    public void doBefore(JoinPoint point, RateLimit rateLimit) {
        String key = generateRateLimitKey(point, rateLimit);
        
        // 使用Redisson的分布式限流器
        RRateLimiter rateLimiter = redissonClient.getRateLimiter(key);
        rateLimiter.expire(Duration.ofHours(1)); // 1 小时后过期
        
        // 设置限流器参数：每个时间窗口允许的请求数和时间窗口
        rateLimiter.trySetRate(RateType.OVERALL, rateLimit.count(), rateLimit.time(), RateIntervalUnit.SECONDS);
        
        // 尝试获取令牌，如果获取失败则限流
        if (!rateLimiter.tryAcquire(1)) {
            throw new BusinessException(ErrorCode.TOO_MANY_REQUEST, rateLimit.message());
        }
    }

    private String generateRateLimitKey(JoinPoint point, RateLimit rateLimit) {
        StringBuilder keyBuilder = new StringBuilder();
        keyBuilder.append("rate_limit:");
        
        // 添加自定义前缀
        if (!rateLimit.key().isEmpty()) {
            keyBuilder.append(rateLimit.key()).append(":");
        }
        
        // 根据限流类型生成不同的key
        String limitKey = getLimitKeyByType(point, rateLimit.limitType());
        keyBuilder.append(limitKey);
        
        return keyBuilder.toString();
    }
    
    private String getLimitKeyByType(JoinPoint point, com.xue.aicode.config.ratelimit.RateLimitType limitType) {
        if (limitType == com.xue.aicode.config.ratelimit.RateLimitType.API) {
            return generateApiKey(point);
        } else if (limitType == com.xue.aicode.config.ratelimit.RateLimitType.USER) {
            return generateUserKey();
        } else if (limitType == com.xue.aicode.config.ratelimit.RateLimitType.IP) {
            return generateIpKey();
        } else {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "不支持的限流类型");
        }
    }
    
    private String generateApiKey(JoinPoint point) {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        return "api:" + method.getDeclaringClass().getSimpleName() + "." + method.getName();
    }
    
    private String generateUserKey() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                User loginUser = userService.getLoginUser(request);
                return "user:" + loginUser.getId();
            } else {
                // 无法获取请求上下文，使用IP限流
                return "ip:" + getClientIP();
            }
        } catch (BusinessException e) {
            // 未登录用户使用IP限流
            return "ip:" + getClientIP();
        }
    }
    
    private String generateIpKey() {
        return "ip:" + getClientIP();
    }
    
    private String getClientIP() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return "unknown";
        }
        HttpServletRequest request = attributes.getRequest();
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 处理多级代理的情况
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip != null ? ip : "unknown";
    }
}
