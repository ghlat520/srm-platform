package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.srm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Quality inspection template entity.
 * Templates are versioned and linked to material categories.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("rc_inspection_template")
public class InspectionTemplate extends BaseEntity {

    private String templateName;

    /** Material category this template applies to */
    private Long materialCategoryId;

    /** Semantic version string, e.g. "1.0", "2.3" */
    @TableField("template_version")
    private String templateVersion;

    /** Status: draft / active / deprecated */
    private String status;
}
