package com.srm.domain.service;

import com.srm.domain.entity.SysMenu;

import java.util.List;

/**
 * System menu service interface.
 */
public interface SysMenuService {

    SysMenu create(SysMenu menu);

    SysMenu update(SysMenu menu);

    SysMenu findById(Long id);

    void softDelete(Long id);

    /**
     * Returns all menus as a tree structure (root nodes with nested children).
     */
    List<SysMenu> tree();

    /**
     * Returns menus accessible by a given role as a tree.
     */
    List<SysMenu> treeByRoleId(Long roleId);

    /**
     * Returns all permission strings for a given user.
     */
    List<String> findPermsByUserId(Long userId);
}
