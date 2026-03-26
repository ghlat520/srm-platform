package com.srm.domain.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.srm.common.exception.BizException;
import com.srm.domain.entity.SysDept;
import com.srm.domain.mapper.SysDeptMapper;
import com.srm.domain.service.SysDeptService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Department service implementation.
 * Tree construction uses parentId grouping to avoid N+1 queries.
 */
@Service
@RequiredArgsConstructor
public class SysDeptServiceImpl implements SysDeptService {

    private final SysDeptMapper sysDeptMapper;

    @Override
    @Transactional
    public SysDept create(SysDept dept) {
        if (!StringUtils.hasText(dept.getDeptName())) {
            throw new BizException("Department name is required");
        }
        if (dept.getParentId() == null) {
            dept.setParentId(0L);
        }
        dept.setStatus(0);
        sysDeptMapper.insert(dept);
        return dept;
    }

    @Override
    @Transactional
    public SysDept update(SysDept dept) {
        findById(dept.getId());
        sysDeptMapper.updateById(dept);
        return findById(dept.getId());
    }

    @Override
    public SysDept findById(Long id) {
        SysDept dept = sysDeptMapper.selectById(id);
        if (dept == null) {
            throw new BizException(404, "Department not found: " + id);
        }
        return dept;
    }

    @Override
    @Transactional
    public void softDelete(Long id) {
        findById(id);
        // Check that no children exist before deleting
        long childCount = sysDeptMapper.selectCount(
                new LambdaQueryWrapper<SysDept>()
                        .eq(SysDept::getParentId, id));
        if (childCount > 0) {
            throw new BizException(400, "Cannot delete department with children");
        }
        sysDeptMapper.deleteById(id);
    }

    @Override
    public List<SysDept> tree() {
        List<SysDept> all = sysDeptMapper.selectList(
                new LambdaQueryWrapper<SysDept>()
                        .eq(SysDept::getStatus, 0)
                        .orderByAsc(SysDept::getSort));
        return buildTree(all, 0L);
    }

    private List<SysDept> buildTree(List<SysDept> all, Long parentId) {
        Map<Long, List<SysDept>> byParent = all.stream()
                .collect(Collectors.groupingBy(SysDept::getParentId));
        return attachChildren(byParent, parentId);
    }

    private List<SysDept> attachChildren(Map<Long, List<SysDept>> byParent, Long parentId) {
        List<SysDept> nodes = byParent.getOrDefault(parentId, new ArrayList<>());
        nodes.forEach(node ->
                node.setChildren(attachChildren(byParent, node.getId())));
        return nodes;
    }
}
