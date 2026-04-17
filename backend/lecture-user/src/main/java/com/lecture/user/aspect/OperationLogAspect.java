package com.lecture.user.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lecture.user.annotation.OperationLog;
import com.lecture.user.entity.SysOperationLog;
import com.lecture.user.service.SysOperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 操作日志切面
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final SysOperationLogService sysOperationLogService;
    private final ObjectMapper objectMapper;

    /**
     * 切点：所有带有@OperationLog注解的方法
     */
    @Pointcut("@annotation(com.lecture.user.annotation.OperationLog)")
    public void operationLogPointcut() {
    }

    /**
     * 环绕通知：记录操作日志
     */
    @Around("operationLogPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        // 获取请求信息
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes != null ? attributes.getRequest() : null;

        // 获取注解信息
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        OperationLog operationLog = signature.getMethod().getAnnotation(OperationLog.class);

        SysOperationLog logEntity = new SysOperationLog();
        logEntity.setModule(operationLog.module());
        logEntity.setOperationType(operationLog.operationType());
        logEntity.setDescription(operationLog.description());
        logEntity.setMethod(signature.getDeclaringTypeName() + "." + signature.getName());

        if (request != null) {
            logEntity.setUrl(request.getRequestURI());
            logEntity.setIp(getClientIp(request));
            logEntity.setUserId(getHeaderLong(request, "X-User-Id"));
            logEntity.setUsername(getHeader(request, "X-Username"));
        }

        // 记录请求参数
        try {
            String params = getParams(joinPoint);
            logEntity.setParams(params.length() > 2000 ? params.substring(0, 2000) : params);
        } catch (Exception e) {
            log.warn("记录请求参数失败: {}", e.getMessage());
        }

        Object result;
        try {
            // 执行目标方法
            result = joinPoint.proceed();
            logEntity.setStatus(1);
        } catch (Throwable e) {
            logEntity.setStatus(0);
            logEntity.setErrorMsg(e.getMessage() != null && e.getMessage().length() > 2000
                    ? e.getMessage().substring(0, 2000) : e.getMessage());
            throw e;
        } finally {
            // 记录返回结果
            try {
                if (result != null) {
                    String resultStr = objectMapper.writeValueAsString(result);
                    logEntity.setResult(resultStr.length() > 2000 ? resultStr.substring(0, 2000) : resultStr);
                }
            } catch (Exception e) {
                log.warn("记录返回结果失败: {}", e.getMessage());
            }
            logEntity.setExecutionTime(System.currentTimeMillis() - startTime);
            logEntity.setCreatedAt(LocalDateTime.now());

            // 异步记录日志
            sysOperationLogService.recordLog(logEntity);
        }

        return result;
    }

    /**
     * 获取客户端IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多次反向代理后取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    /**
     * 获取请求头
     */
    private String getHeader(HttpServletRequest request, String name) {
        return request.getHeader(name);
    }

    /**
     * 获取请求头Long值
     */
    private Long getHeaderLong(HttpServletRequest request, String name) {
        String value = request.getHeader(name);
        if (value != null && !value.isEmpty()) {
            try {
                return Long.parseLong(value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * 获取请求参数
     */
    private String getParams(ProceedingJoinPoint joinPoint) throws Exception {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] paramNames = signature.getParameterNames();
        Object[] args = joinPoint.getArgs();

        if (paramNames == null || paramNames.length == 0) {
            return "{}";
        }

        Map<String, Object> params = new HashMap<>();
        for (int i = 0; i < paramNames.length; i++) {
            if (args[i] instanceof MultipartFile) {
                params.put(paramNames[i], "file");
            } else if (args[i] instanceof HttpServletRequest) {
                params.put(paramNames[i], "request");
            } else {
                params.put(paramNames[i], args[i]);
            }
        }
        return objectMapper.writeValueAsString(params);
    }
}
