package com.srm.domain.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.srm.common.exception.BizException;
import com.srm.domain.entity.Supplier;
import com.srm.domain.entity.SupplierCategory;
import com.srm.domain.mapper.SupplierCategoryMapper;
import com.srm.domain.mapper.SupplierMapper;
import com.srm.domain.service.SupplierCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Supplier category service implementation.
 */
@Service
@RequiredArgsConstructor
public class SupplierCategoryServiceImpl implements SupplierCategoryService {

    private final SupplierCategoryMapper categoryMapper;
    private final SupplierMapper supplierMapper;

    @Override
    @Transactional
    public SupplierCategory create(SupplierCategory category) {
        if (!StringUtils.hasText(category.getCategoryName())) {
            throw new BizException("Category name is required");
        }
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        if (category.getSort() == null) {
            category.setSort(0);
        }
        categoryMapper.insert(category);
        return category;
    }

    @Override
    @Transactional
    public SupplierCategory update(SupplierCategory category) {
        findById(category.getId());
        categoryMapper.updateById(category);
        return categoryMapper.selectById(category.getId());
    }

    @Override
    public SupplierCategory findById(Long id) {
        SupplierCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BizException(404, "Supplier category not found: " + id);
        }
        return category;
    }

    @Override
    public List<SupplierCategory> listAll() {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<SupplierCategory>()
                        .orderByAsc(SupplierCategory::getParentId)
                        .orderByAsc(SupplierCategory::getSort));
    }

    @Override
    public List<SupplierCategory> listChildren(Long parentId) {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<SupplierCategory>()
                        .eq(SupplierCategory::getParentId, parentId)
                        .orderByAsc(SupplierCategory::getSort));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        findById(id);
        // Prevent deletion if there are child categories
        long childCount = categoryMapper.selectCount(
                new LambdaQueryWrapper<SupplierCategory>()
                        .eq(SupplierCategory::getParentId, id));
        if (childCount > 0) {
            throw new BizException("Cannot delete category with child categories");
        }
        categoryMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void assignToSupplier(Long supplierId, Long categoryId, Integer level) {
        Supplier supplier = supplierMapper.selectById(supplierId);
        if (supplier == null) {
            throw new BizException(404, "Supplier not found: " + supplierId);
        }
        findById(categoryId);
        // Store category assignment on the supplier's businessCategory field using categoryId
        Supplier updated = new Supplier();
        updated.setId(supplierId);
        updated.setBusinessCategory(String.valueOf(categoryId));
        supplierMapper.updateById(updated);
    }
}
