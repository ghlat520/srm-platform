package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.srm.common.entity.BaseEntity;
import com.srm.common.enums.PurchaseOrderStatusEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Purchase order header entity (FR-7, FR-8).
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("srm_purchase_order")
public class PurchaseOrder extends BaseEntity {

    /** Auto-generated PO number */
    private String poNumber;

    private Long supplierId;

    /** FR-8 state machine */
    private String status;

    private BigDecimal totalAmount;

    /** Approval level: officer / manager / director */
    private String approvalLevel;

    private Long approverId;

    private LocalDate expectedDeliveryDate;

    private String deliveryWarehouse;

    private String remarks;

    /**
     * Validates and returns new PO with updated status (immutable).
     */
    public PurchaseOrder withStatus(String nextStatus) {
        PurchaseOrderStatusEnum.fromCode(this.status).validateTransition(nextStatus);
        PurchaseOrder updated = new PurchaseOrder();
        updated.setId(this.getId());
        updated.setTenantId(this.getTenantId());
        updated.setPoNumber(this.poNumber);
        updated.setSupplierId(this.supplierId);
        updated.setTotalAmount(this.totalAmount);
        updated.setApprovalLevel(this.approvalLevel);
        updated.setApproverId(this.approverId);
        updated.setExpectedDeliveryDate(this.expectedDeliveryDate);
        updated.setDeliveryWarehouse(this.deliveryWarehouse);
        updated.setRemarks(this.remarks);
        updated.setStatus(nextStatus);
        return updated;
    }

    /**
     * Determines approval level based on total amount (FR-7).
     */
    public static String resolveApprovalLevel(BigDecimal amount) {
        if (amount.compareTo(new BigDecimal("10000")) < 0) {
            return "officer";
        } else if (amount.compareTo(new BigDecimal("100000")) < 0) {
            return "manager";
        } else {
            return "director";
        }
    }
}
