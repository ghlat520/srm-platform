package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.srm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Material/product catalog entity (FR-1).
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("srm_material")
public class Material extends BaseEntity {

    private String materialCode;
    private String materialName;
    private String category;
    private String unit;
    private String specifications;
    private String description;
}
