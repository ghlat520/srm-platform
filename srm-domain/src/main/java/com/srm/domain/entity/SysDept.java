package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.srm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * Department entity — supports tree structure via parentId.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dept")
public class SysDept extends BaseEntity {

    /** Department name */
    private String deptName;

    /** Parent department ID (0 = root) */
    private Long parentId;

    /** Display order */
    private Integer sort;

    /** Department leader name */
    private String leader;

    /** Department phone */
    private String phone;

    /** Status: 0 = normal, 1 = disabled */
    private Integer status;

    /** Child departments (not persisted, populated at runtime) */
    @TableField(exist = false)
    private List<SysDept> children;
}
