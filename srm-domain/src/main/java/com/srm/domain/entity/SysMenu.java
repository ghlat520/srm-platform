package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.srm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * System menu/permission entity.
 * menuType: M=directory, C=menu, F=button(permission).
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_menu")
public class SysMenu extends BaseEntity {

    /** Menu display name */
    private String menuName;

    /** Parent menu ID (0 = root) */
    private Long parentId;

    /** Route path */
    private String path;

    /** Frontend component path */
    private String component;

    /** Menu type: M=directory, C=menu, F=button */
    private String menuType;

    /** Permission identifier (e.g. sys:user:list) */
    private String perms;

    /** Icon name */
    private String icon;

    /** Display order */
    private Integer sort;

    /** Status: 0 = normal, 1 = disabled */
    private Integer status;

    /** Whether to show in sidebar: 0 = yes, 1 = hidden */
    private Integer visible;

    /** Child menus (not persisted, populated at runtime) */
    @TableField(exist = false)
    private List<SysMenu> children;

    /** Alias for frontend el-tree which uses { label: 'name' } */
    @JsonProperty("name")
    public String getName() {
        return menuName;
    }
}
