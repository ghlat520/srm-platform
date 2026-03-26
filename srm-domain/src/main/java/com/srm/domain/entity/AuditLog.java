package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.srm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * Immutable audit trail for all data changes and state transitions (FR-14).
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("srm_audit_log")
public class AuditLog extends BaseEntity {

    private String entityType;
    private Long entityId;
    private String actionType;
    private String beforeJson;
    private String afterJson;
    private Long operatorId;
    private String operatorIp;
    private LocalDateTime operatedAt;
}
