package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.srm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Data dictionary entry entity.
 * Groups of entries share the same dictType.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict")
public class SysDict extends BaseEntity {

    /**
     * Dictionary type code (e.g. supplier_status, purchase_order_status).
     * All entries with the same dictType form one dictionary group.
     */
    private String dictType;

    /** Human-readable label */
    private String dictLabel;

    /** Stored value */
    private String dictValue;

    /** Display order within the dictionary group */
    private Integer sort;

    /** Status: 0 = normal, 1 = disabled */
    private Integer status;

    /** Optional remark */
    private String remark;
}
