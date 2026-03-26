package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.srm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * Supplier blacklist record entity.
 * Blacklisting a supplier automatically freezes related active orders.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sup_blacklist")
public class SupplierBlacklist extends BaseEntity {

    private Long supplierId;

    /** Reason for blacklisting */
    private String reason;

    /** Date the supplier was added to the blacklist */
    private LocalDate blacklistDate;

    /** Date the blacklist entry was released (lifted); null if still active */
    private LocalDate releaseDate;

    /** Operator who performed the blacklist action */
    private String operator;

    /** Status: active / released */
    private String status;
}
