package com.srm.domain.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.domain.entity.SupplierBlacklist;

/**
 * Supplier blacklist service interface.
 */
public interface SupplierBlacklistService {

    /**
     * Adds a supplier to the blacklist and freezes all active purchase orders
     * for that supplier.
     */
    SupplierBlacklist blacklist(Long supplierId, String reason, String operator);

    /**
     * Releases the active blacklist entry for a supplier.
     */
    SupplierBlacklist release(Long supplierId, String operator);

    SupplierBlacklist findActiveBySupplier(Long supplierId);

    Page<SupplierBlacklist> list(int page, int limit, String status);
}
