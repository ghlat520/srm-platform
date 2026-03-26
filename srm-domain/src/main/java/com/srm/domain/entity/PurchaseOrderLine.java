package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.srm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * PO line item entity (FR-7, FR-9).
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("srm_purchase_order_line")
public class PurchaseOrderLine extends BaseEntity {

    private Long purchaseOrderId;
    private Long materialId;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private LocalDate deliveryDate;
    private String warehouseLocation;
    private BigDecimal receivedQuantity;
    private String lineStatus;
}
