package com.srm.domain.service;

import com.srm.domain.entity.SupplierCategory;

import java.util.List;

/**
 * Supplier category service interface — tree-structured categories.
 */
public interface SupplierCategoryService {

    SupplierCategory create(SupplierCategory category);

    SupplierCategory update(SupplierCategory category);

    SupplierCategory findById(Long id);

    /** Returns all categories as a flat list ordered for tree reconstruction. */
    List<SupplierCategory> listAll();

    /** Returns direct children of the given parent (0 = root children). */
    List<SupplierCategory> listChildren(Long parentId);

    void delete(Long id);

    /**
     * Assigns a supplier to a category with the given tier level.
     */
    void assignToSupplier(Long supplierId, Long categoryId, Integer level);
}
