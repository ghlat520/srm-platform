package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.srm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * Return-to-supplier order entity (generated after a failed quality inspection).
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("rc_return")
public class ReturnOrder extends BaseEntity {

    private Long supplierId;

    /** Quality inspection that triggered the return */
    private Long inspectionId;

    /** Return reason description */
    private String reason;

    /** Quantity to be returned */
    private BigDecimal qty;

    /** Status: pending / approved / shipped / completed / rejected */
    private String status;
}
