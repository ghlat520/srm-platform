package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.srm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Purchase order change log entity.
 * Records every field-level change to a purchase order for full audit trail.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("po_order_change")
public class PurchaseOrderChange extends BaseEntity {

    private Long orderId;

    /** Change type: amount / delivery_date / quantity / status / supplier */
    private String changeType;

    /** Serialized value before the change */
    private String beforeValue;

    /** Serialized value after the change */
    private String afterValue;

    /** Business reason for the change */
    private String reason;

    /** Operator who made the change */
    private String operator;
}
