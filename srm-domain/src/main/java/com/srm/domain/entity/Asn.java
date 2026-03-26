package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.srm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * Advance Ship Notice (ASN) header entity.
 * Supplier notifies the buyer of an impending delivery before it arrives.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("rc_asn")
public class Asn extends BaseEntity {

    private Long supplierId;

    private Long orderId;

    /** Auto-generated ASN number */
    private String asnNo;

    /** Expected arrival date at the warehouse */
    private LocalDate expectedDate;

    /** Status: draft / submitted / received / cancelled */
    private String status;
}
