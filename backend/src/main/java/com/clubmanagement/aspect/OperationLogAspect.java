package com.clubmanagement.aspect;

import com.clubmanagement.common.Result;
import com.clubmanagement.entity.SysUser;
import com.clubmanagement.service.SysLogService;
import com.clubmanagement.service.SysUserService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@Aspect
@Component
public class OperationLogAspect {

    @Autowired
    private SysLogService sysLogService;

    @Autowired
    private SysUserService sysUserService;

    @Around("execution(* com.clubmanagement.controller..*(..))")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes != null ? attributes.getRequest() : null;
        if (request == null || !(result instanceof Result)) {
            return result;
        }

        Result<?> response = (Result<?>) result;
        if (response.getCode() != 200) {
            return result;
        }

        String uri = request.getRequestURI();
        String method = request.getMethod();
        if (!shouldLog(uri, method)) {
            return result;
        }

        String username = resolveUsername(request, uri, response);
        String operatorName = resolveOperatorName(request, uri, response);
        sysLogService.addLog(username, operatorName, resolveOperationType(uri, method), buildContent(uri, method), getClientIp(request));
        return result;
    }

    private boolean shouldLog(String uri, String method) {
        if (uri.startsWith("/api/log") || uri.startsWith("/api/file")) {
            return false;
        }
        if ("/api/auth/login".equals(uri)) {
            return true;
        }
        return "POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method) || "DELETE".equalsIgnoreCase(method);
    }

    private String resolveUsername(HttpServletRequest request, String uri, Result<?> response) {
        if ("/api/auth/login".equals(uri)) {
            SysUser user = extractLoginUser(response);
            return user != null ? user.getUsername() : "anonymous";
        }
        Object userId = request.getAttribute("userId");
        if (userId instanceof Long) {
            SysUser currentUser = sysUserService.findById((Long) userId);
            if (currentUser != null) {
                return currentUser.getUsername();
            }
        }
        Object username = request.getAttribute("username");
        return username != null ? String.valueOf(username) : "anonymous";
    }

    private String resolveOperatorName(HttpServletRequest request, String uri, Result<?> response) {
        if ("/api/auth/login".equals(uri)) {
            SysUser user = extractLoginUser(response);
            if (user != null) {
                return user.getName() != null ? user.getName() : user.getUsername();
            }
            return "anonymous";
        }
        Object userId = request.getAttribute("userId");
        if (userId instanceof Long) {
            SysUser currentUser = sysUserService.findById((Long) userId);
            if (currentUser != null) {
                return currentUser.getName() != null ? currentUser.getName() : currentUser.getUsername();
            }
        }
        return resolveUsername(request, uri, response);
    }

    @SuppressWarnings("unchecked")
    private SysUser extractLoginUser(Result<?> response) {
        if (!(response.getData() instanceof Map)) {
            return null;
        }
        Object user = ((Map<String, Object>) response.getData()).get("user");
        return user instanceof SysUser ? (SysUser) user : null;
    }

    private String resolveOperationType(String uri, String method) {
        if ("/api/auth/login".equals(uri)) {
            return "登录";
        }
        if ("DELETE".equalsIgnoreCase(method)) {
            return "删除";
        }
        if ("POST".equalsIgnoreCase(method)) {
            return "新增";
        }
        return "修改";
    }

    private String buildContent(String uri, String method) {
        if ("/api/auth/login".equals(uri)) {
            return "用户登录系统";
        }
        return method + " " + uri;
    }

    private String getClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isEmpty()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}