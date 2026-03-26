package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.srm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * System role entity.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
public class SysRole extends BaseEntity {

    /** Role display name */
    private String roleName;

    /** Role identifier key (e.g. ADMIN, PROCUREMENT_MANAGER) */
    private String roleKey;

    /** Display order */
    private Integer sort;

    /** Status: 0 = normal, 1 = disabled */
    private Integer status;

    /**
     * Data scope: 1=all, 2=custom, 3=dept, 4=dept+child, 5=self only.
     */
    private Integer dataScope;
}
