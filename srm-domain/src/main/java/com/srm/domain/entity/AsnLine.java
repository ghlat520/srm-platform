package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.srm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * ASN line item entity — maps shipped quantity to a purchase order line.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("rc_asn_line")
public class AsnLine extends BaseEntity {

    private Long asnId;

    private Long orderLineId;

    /** Quantity being shipped in this ASN */
    private BigDecimal shippedQty;
}
