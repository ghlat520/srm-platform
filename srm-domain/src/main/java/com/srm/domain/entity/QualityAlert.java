package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.srm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("srm_quality_alert")
public class QualityAlert extends BaseEntity {
    private Long supplierId;
    private String alertType;
    private String message;
    private BigDecimal passRate;
    private BigDecimal threshold;
    private String status;
}
