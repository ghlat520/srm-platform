package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.srm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Goods receiving record entity (FR-9).
 * Partial receiving across multiple deliveries is supported.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("srm_goods_receiving")
public class GoodsReceiving extends BaseEntity {

    private Long purchaseOrderId;
    private Long purchaseOrderLineId;
    private Long materialId;
    private BigDecimal receivedQuantity;
    private LocalDate receivingDate;
    private String warehouseLocation;
    private String batchNumber;
    private String lotNumber;
    /** Status: pending_inspection / accepted / rejected */
    private String status;
}
