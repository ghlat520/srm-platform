package com.srm.domain.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.exception.BizException;
import com.srm.domain.entity.SysRole;
import com.srm.domain.entity.SysRoleMenu;
import com.srm.domain.mapper.SysRoleMapper;
import com.srm.domain.mapper.SysRoleMenuMapper;
import com.srm.domain.service.SysRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * System role service implementation.
 */
@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl implements SysRoleService {

    private final SysRoleMapper sysRoleMapper;
    private final SysRoleMenuMapper sysRoleMenuMapper;

    @Override
    @Transactional
    public SysRole create(SysRole role) {
        if (!StringUtils.hasText(role.getRoleName())) {
            throw new BizException("Role name is required");
        }
        if (!StringUtils.hasText(role.getRoleKey())) {
            throw new BizException("Role key is required");
        }
        long count = sysRoleMapper.selectCount(
                new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getRoleKey, role.getRoleKey()));
        if (count > 0) {
            throw new BizException(409, "Role key already exists: " + role.getRoleKey());
        }
        role.setStatus(0);
        sysRoleMapper.insert(role);
        return role;
    }

    @Override
    @Transactional
    public SysRole update(SysRole role) {
        findById(role.getId());
        sysRoleMapper.updateById(role);
        return findById(role.getId());
    }

    @Override
    public SysRole findById(Long id) {
        SysRole role = sysRoleMapper.selectById(id);
        if (role == null) {
            throw new BizException(404, "Role not found: " + id);
        }
        return role;
    }

    @Override
    @Transactional
    public void softDelete(Long id) {
        findById(id);
        sysRoleMapper.deleteById(id);
    }

    @Override
    public Page<SysRole> list(int page, int limit, String keyword) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(SysRole::getRoleName, keyword)
                   .or()
                   .like(SysRole::getRoleKey, keyword);
        }
        wrapper.orderByAsc(SysRole::getSort);
        return sysRoleMapper.selectPage(new Page<>(page, limit), wrapper);
    }

    @Override
    public List<SysRole> findByUserId(Long userId) {
        return sysRoleMapper.selectRolesByUserId(userId);
    }

    @Override
    public List<Long> getMenuIds(Long roleId) {
        findById(roleId);
        List<SysRoleMenu> roleMenus = sysRoleMenuMapper.selectList(
                new LambdaQueryWrapper<SysRoleMenu>()
                        .eq(SysRoleMenu::getRoleId, roleId));
        return roleMenus.stream().map(SysRoleMenu::getMenuId).toList();
    }

    @Override
    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        findById(roleId);
        // Remove existing assignments
        sysRoleMenuMapper.delete(
                new LambdaQueryWrapper<SysRoleMenu>()
                        .eq(SysRoleMenu::getRoleId, roleId));
        // Insert new assignments
        if (menuIds != null) {
            menuIds.forEach(menuId -> {
                SysRoleMenu roleMenu = SysRoleMenu.builder()
                        .roleId(roleId)
                        .menuId(menuId)
                        .build();
                sysRoleMenuMapper.insert(roleMenu);
            });
        }
    }
}
