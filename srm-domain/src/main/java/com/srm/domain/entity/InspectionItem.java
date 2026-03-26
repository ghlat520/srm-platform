package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.srm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Individual inspection check item within a template.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("rc_inspection_item")
public class InspectionItem extends BaseEntity {

    private Long templateId;

    /** Name of the inspection item, e.g. "外观检查", "尺寸公差" */
    private String itemName;

    /** Nominal standard value description */
    private String standardValue;

    /** Allowable tolerance range description */
    private String tolerance;

    /** Inspection method description */
    private String method;

    /** Whether this item is mandatory for a passing result */
    private Boolean required;
}
