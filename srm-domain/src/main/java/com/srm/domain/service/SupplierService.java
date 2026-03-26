package com.srm.domain.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.domain.entity.Supplier;

/**
 * Supplier service interface (FR-1, FR-4, FR-5).
 */
public interface SupplierService {

    Supplier create(Supplier supplier);

    Supplier update(Supplier supplier);

    Supplier findById(Long id);

    Page<Supplier> list(int page, int limit, String keyword, String status, String businessCategory);

    Supplier transitionStatus(Long id, String targetStatus, String reason);

    void softDelete(Long id);

    /**
     * Processes a supplier approval or rejection.
     * Transitions status to "approved" (active) or back to "prospective" on rejection.
     */
    Supplier approveSupplier(Long id, boolean approved, String reason);

    /**
     * Assigns a category and tier level to a supplier.
     */
    Supplier assignCategory(Long supplierId, Long categoryId, Integer level);
}
