package com.xue.aicode.aop;

import com.xue.aicode.annotation.AuthCheck;
import com.xue.aicode.common.ResultUtils;
import com.xue.aicode.entity.User;
import com.xue.aicode.exception.BusinessException;
import com.xue.aicode.exception.ErrorCode;
import com.xue.aicode.model.UserRoleEnum;
import com.xue.aicode.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * @author xuehw
 * @version 1.0
 * @date 2025-08-16 15:54
 * @description :
 */
@Aspect
@Component
public class AuthInterceptor {

    @Resource
    private UserService userService;


    @Around("@annotation(authCheck)")
        public Object doInterceptor(ProceedingJoinPoint joinPoint, AuthCheck authCheck) throws Throwable {
        String role = authCheck.mustRole();
        RequestAttributes requestAttributes = RequestContextHolder.currentRequestAttributes();
        HttpServletRequest httpServletRequest = ((ServletRequestAttributes) requestAttributes).getRequest();
        User loginUser = userService.getLoginUser(httpServletRequest);
        UserRoleEnum mustRoleEnum  = UserRoleEnum.getEnumByValue(role);
        if(mustRoleEnum == null){
            //不需要权限，放行
            return joinPoint.proceed();
        }
        String userRole = loginUser.getUserRole();
        UserRoleEnum currentUserRoleEnum = UserRoleEnum.getEnumByValue(userRole);
        if(currentUserRoleEnum == null){
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        //如果要求管理员权限，但是该用户不是管理员
        if (mustRoleEnum == UserRoleEnum.ADMIN && currentUserRoleEnum != UserRoleEnum.ADMIN){
            //不通过
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        return joinPoint.proceed();
    }
}
