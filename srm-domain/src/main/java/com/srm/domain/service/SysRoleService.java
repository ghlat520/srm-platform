package com.srm.domain.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.domain.entity.SysRole;

import java.util.List;

/**
 * System role service interface.
 */
public interface SysRoleService {

    SysRole create(SysRole role);

    SysRole update(SysRole role);

    SysRole findById(Long id);

    void softDelete(Long id);

    Page<SysRole> list(int page, int limit, String keyword);

    /**
     * Returns all roles assigned to a given user.
     */
    List<SysRole> findByUserId(Long userId);

    /**
     * Returns menu IDs assigned to a role.
     */
    List<Long> getMenuIds(Long roleId);

    /**
     * Assigns menu permissions to a role, replacing existing assignments.
     */
    void assignMenus(Long roleId, List<Long> menuIds);
}
