package com.srm.domain.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.srm.common.exception.BizException;
import com.srm.domain.entity.SysMenu;
import com.srm.domain.mapper.SysMenuMapper;
import com.srm.domain.service.SysMenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * System menu service implementation.
 * Tree construction uses parentId grouping to avoid N+1 queries.
 */
@Service
@RequiredArgsConstructor
public class SysMenuServiceImpl implements SysMenuService {

    private final SysMenuMapper sysMenuMapper;

    @Override
    @Transactional
    public SysMenu create(SysMenu menu) {
        if (!StringUtils.hasText(menu.getMenuName())) {
            throw new BizException("Menu name is required");
        }
        if (!StringUtils.hasText(menu.getMenuType())) {
            throw new BizException("Menu type is required");
        }
        if (menu.getParentId() == null) {
            menu.setParentId(0L);
        }
        menu.setStatus(0);
        sysMenuMapper.insert(menu);
        return menu;
    }

    @Override
    @Transactional
    public SysMenu update(SysMenu menu) {
        findById(menu.getId());
        sysMenuMapper.updateById(menu);
        return findById(menu.getId());
    }

    @Override
    public SysMenu findById(Long id) {
        SysMenu menu = sysMenuMapper.selectById(id);
        if (menu == null) {
            throw new BizException(404, "Menu not found: " + id);
        }
        return menu;
    }

    @Override
    @Transactional
    public void softDelete(Long id) {
        findById(id);
        sysMenuMapper.deleteById(id);
    }

    @Override
    public List<SysMenu> tree() {
        List<SysMenu> all = sysMenuMapper.selectList(
                new LambdaQueryWrapper<SysMenu>()
                        .eq(SysMenu::getStatus, 0)
                        .orderByAsc(SysMenu::getSort));
        return buildTree(all, 0L);
    }

    @Override
    public List<SysMenu> treeByRoleId(Long roleId) {
        List<SysMenu> menus = sysMenuMapper.selectMenusByRoleId(roleId);
        return buildTree(menus, 0L);
    }

    @Override
    public List<String> findPermsByUserId(Long userId) {
        return sysMenuMapper.selectPermsByUserId(userId);
    }

    /**
     * Recursively builds a tree from a flat list using parentId.
     */
    private List<SysMenu> buildTree(List<SysMenu> all, Long parentId) {
        Map<Long, List<SysMenu>> byParent = all.stream()
                .collect(Collectors.groupingBy(SysMenu::getParentId));
        return attachChildren(all, byParent, parentId);
    }

    private List<SysMenu> attachChildren(List<SysMenu> all,
                                          Map<Long, List<SysMenu>> byParent,
                                          Long parentId) {
        List<SysMenu> nodes = byParent.getOrDefault(parentId, new ArrayList<>());
        nodes.forEach(node ->
                node.setChildren(attachChildren(all, byParent, node.getId())));
        return nodes;
    }
}
