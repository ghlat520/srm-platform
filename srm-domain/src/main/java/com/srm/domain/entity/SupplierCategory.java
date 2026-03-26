package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.srm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Supplier category entity — supports an unlimited-depth tree via parentId.
 * Root nodes have parentId = 0.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sup_category")
public class SupplierCategory extends BaseEntity {

    /** Category name */
    private String categoryName;

    /** Parent category ID; 0 for root */
    private Long parentId;

    /** Display sort order within the same parent */
    private Integer sort;

    /** Optional description */
    private String description;
}
