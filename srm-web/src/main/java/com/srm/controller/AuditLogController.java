package com.srm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.response.Result;
import com.srm.domain.entity.AuditLog;
import com.srm.domain.mapper.AuditLogMapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/v1/sys/audit-log")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditLogMapper auditLogMapper;

    @GetMapping
    public Result<Page<AuditLog>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String actionType,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) Long entityId,
            @RequestParam(required = false) String username) {
        LambdaQueryWrapper<AuditLog> wrapper = buildWrapper(actionType, entityType, entityId);
        return Result.success(auditLogMapper.selectPage(new Page<>(page, size), wrapper));
    }

    @GetMapping("/export")
    public void export(
            @RequestParam(required = false) String actionType,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) Long entityId,
            HttpServletResponse response) throws Exception {
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition",
                "attachment; filename=" + URLEncoder.encode("操作日志.csv", StandardCharsets.UTF_8));
        response.getOutputStream().write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
        PrintWriter writer = new PrintWriter(response.getOutputStream(), true, StandardCharsets.UTF_8);
        writer.println("ID,实体类型,实体ID,操作类型,操作人ID,操作IP,操作时间");
        LambdaQueryWrapper<AuditLog> wrapper = buildWrapper(actionType, entityType, entityId);
        List<AuditLog> list = auditLogMapper.selectList(wrapper);
        for (AuditLog log : list) {
            writer.printf("%s,%s,%s,%s,%s,%s,%s%n",
                    log.getId(), csv(log.getEntityType()), log.getEntityId(),
                    csv(log.getActionType()), log.getOperatorId(),
                    csv(log.getOperatorIp()), log.getOperatedAt());
        }
        writer.flush();
    }

    private LambdaQueryWrapper<AuditLog> buildWrapper(String actionType, String entityType, Long entityId) {
        LambdaQueryWrapper<AuditLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(actionType)) {
            wrapper.eq(AuditLog::getActionType, actionType);
        }
        if (StringUtils.hasText(entityType)) {
            wrapper.eq(AuditLog::getEntityType, entityType);
        }
        if (entityId != null) {
            wrapper.eq(AuditLog::getEntityId, entityId);
        }
        wrapper.orderByDesc(AuditLog::getOperatedAt);
        return wrapper;
    }

    private String csv(String val) {
        if (val == null) return "";
        if (val.contains(",") || val.contains("\"") || val.contains("\n")) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }
}
