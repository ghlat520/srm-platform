package com.srm.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.srm.common.response.Result;
import com.srm.domain.entity.AuditLog;
import com.srm.domain.mapper.AuditLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AuditLogAspect {

    private final AuditLogMapper auditLogMapper;
    private final ObjectMapper objectMapper;

    @Around("execution(* com.srm.controller.*.create(..)) || " +
            "execution(* com.srm.controller.*.update(..)) || " +
            "execution(* com.srm.controller.*.delete(..)) || " +
            "execution(* com.srm.controller.*.transitionStatus(..)) || " +
            "execution(* com.srm.controller.*.approve(..)) || " +
            "execution(* com.srm.controller.*.reject(..)) || " +
            "execution(* com.srm.controller.*.submit(..)) || " +
            "execution(* com.srm.controller.*.cancel(..)) || " +
            "execution(* com.srm.controller.*.receive(..)) || " +
            "execution(* com.srm.controller.*.record(..))")
    public Object auditLog(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String entityType = className.replace("Controller", "");

        String actionType = resolveActionType(methodName);

        // Capture input arguments as "before" snapshot
        String beforeJson = null;
        Object[] args = joinPoint.getArgs();
        for (Object arg : args) {
            if (arg != null && !(arg instanceof Long) && !(arg instanceof String)
                    && !(arg instanceof Boolean) && !(arg instanceof Integer)) {
                try {
                    beforeJson = objectMapper.writeValueAsString(arg);
                } catch (Exception ignored) {}
                break;
            }
        }

        // Execute the actual method
        Object result = joinPoint.proceed();

        // Record audit log
        try {
            AuditLog auditLogEntry = new AuditLog();
            auditLogEntry.setEntityType(entityType);
            auditLogEntry.setActionType(actionType);
            auditLogEntry.setOperatedAt(LocalDateTime.now());

            // Extract entity ID: first try path variable (Long arg), then try Result.data.getId()
            Long entityId = extractEntityIdFromArgs(args);
            if (entityId == null) {
                entityId = extractEntityIdFromResult(result);
            }
            auditLogEntry.setEntityId(entityId);

            // Capture result as "after" snapshot
            if (result != null) {
                try {
                    auditLogEntry.setAfterJson(objectMapper.writeValueAsString(result));
                } catch (Exception ignored) {}
            }
            if (beforeJson != null) {
                auditLogEntry.setBeforeJson(beforeJson);
            }

            // Get operator info
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getName() != null) {
                auditLogEntry.setOperatorId(0L);
            }

            // Get IP
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                auditLogEntry.setOperatorIp(request.getRemoteAddr());
            }

            auditLogMapper.insert(auditLogEntry);
        } catch (Exception e) {
            log.warn("Failed to record audit log: {}", e.getMessage());
        }

        return result;
    }

    private Long extractEntityIdFromArgs(Object[] args) {
        for (Object arg : args) {
            if (arg instanceof Long longArg) {
                return longArg;
            }
        }
        return null;
    }

    /**
     * For create operations, the entity ID is in Result.data.getId().
     * Uses reflection to extract it from the response object.
     */
    private Long extractEntityIdFromResult(Object result) {
        if (!(result instanceof Result<?> r) || r.getData() == null) {
            return null;
        }
        Object data = r.getData();
        try {
            Method getId = data.getClass().getMethod("getId");
            Object id = getId.invoke(data);
            if (id instanceof Long longId) {
                return longId;
            }
        } catch (Exception ignored) {
            // Not all Result.data objects have getId()
        }
        return null;
    }

    private String resolveActionType(String methodName) {
        if (methodName.startsWith("create") || methodName.equals("receive") || methodName.equals("record")) {
            return "create";
        } else if (methodName.startsWith("update")) {
            return "update";
        } else if (methodName.startsWith("delete")) {
            return "delete";
        } else {
            return "state_change";
        }
    }
}
