package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.srm.common.entity.BaseEntity;
import com.srm.common.enums.RequisitionStatusEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Purchase requisition entity (demand-side creation before PO generation).
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("po_requisition")
public class PurchaseRequisition extends BaseEntity {

    /** Requesting department ID */
    private Long deptId;

    /** Material being requested */
    private Long materialId;

    /** Requested quantity */
    private BigDecimal quantity;

    /** Expected delivery date */
    private LocalDate expectedDeliveryDate;

    /** Person who raised the requisition */
    private String requester;

    /** Lifecycle status */
    private String status;

    /** ID of the purchase order this requisition was converted into; null if not yet converted */
    private Long convertedPoId;

    /**
     * Returns a new PurchaseRequisition with the updated status (immutable pattern).
     */
    public PurchaseRequisition withStatus(String nextStatus) {
        RequisitionStatusEnum current = RequisitionStatusEnum.fromCode(this.status);
        current.validateTransition(nextStatus);
        PurchaseRequisition updated = new PurchaseRequisition();
        updated.setId(this.getId());
        updated.setTenantId(this.getTenantId());
        updated.setDeptId(this.deptId);
        updated.setMaterialId(this.materialId);
        updated.setQuantity(this.quantity);
        updated.setExpectedDeliveryDate(this.expectedDeliveryDate);
        updated.setRequester(this.requester);
        updated.setConvertedPoId(this.convertedPoId);
        updated.setStatus(nextStatus);
        return updated;
    }
}
