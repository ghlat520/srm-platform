package com.srm.domain.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.exception.BizException;
import com.srm.domain.entity.PurchaseOrder;
import com.srm.domain.entity.SupplierBlacklist;
import com.srm.domain.mapper.PurchaseOrderMapper;
import com.srm.domain.mapper.SupplierBlacklistMapper;
import com.srm.domain.mapper.SupplierMapper;
import com.srm.domain.service.SupplierBlacklistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;

/**
 * Supplier blacklist service implementation.
 * Blacklisting a supplier also freezes all active purchase orders for that supplier.
 */
@Service
@RequiredArgsConstructor
public class SupplierBlacklistServiceImpl implements SupplierBlacklistService {

    private final SupplierBlacklistMapper blacklistMapper;
    private final SupplierMapper supplierMapper;
    private final PurchaseOrderMapper purchaseOrderMapper;

    @Override
    @Transactional
    public SupplierBlacklist blacklist(Long supplierId, String reason, String operator) {
        if (supplierMapper.selectById(supplierId) == null) {
            throw new BizException(404, "Supplier not found: " + supplierId);
        }
        if (!StringUtils.hasText(reason)) {
            throw new BizException("Blacklist reason is required");
        }
        // Check for existing active blacklist entry
        SupplierBlacklist existing = findActiveBySupplier(supplierId);
        if (existing != null) {
            throw new BizException("Supplier is already blacklisted");
        }

        SupplierBlacklist entry = new SupplierBlacklist();
        entry.setSupplierId(supplierId);
        entry.setReason(reason);
        entry.setBlacklistDate(LocalDate.now());
        entry.setOperator(operator);
        entry.setStatus("active");
        blacklistMapper.insert(entry);

        // Freeze all active purchase orders for the supplier
        freezeActiveOrders(supplierId);

        // Transition supplier status to blacklisted
        com.srm.domain.entity.Supplier supplier = supplierMapper.selectById(supplierId);
        if (supplier != null) {
            com.srm.domain.entity.Supplier updated = supplier.withStatus("blacklisted");
            supplierMapper.updateById(updated);
        }

        return entry;
    }

    @Override
    @Transactional
    public SupplierBlacklist release(Long supplierId, String operator) {
        SupplierBlacklist active = findActiveBySupplier(supplierId);
        if (active == null) {
            throw new BizException("No active blacklist entry found for supplier: " + supplierId);
        }
        active.setReleaseDate(LocalDate.now());
        active.setStatus("released");
        blacklistMapper.updateById(active);
        return active;
    }

    @Override
    public SupplierBlacklist findActiveBySupplier(Long supplierId) {
        return blacklistMapper.selectOne(
                new LambdaQueryWrapper<SupplierBlacklist>()
                        .eq(SupplierBlacklist::getSupplierId, supplierId)
                        .eq(SupplierBlacklist::getStatus, "active")
                        .last("LIMIT 1"));
    }

    @Override
    public Page<SupplierBlacklist> list(int page, int limit, String status) {
        LambdaQueryWrapper<SupplierBlacklist> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(SupplierBlacklist::getStatus, status);
        }
        wrapper.orderByDesc(SupplierBlacklist::getBlacklistDate);
        return blacklistMapper.selectPage(new Page<>(page, limit), wrapper);
    }

    private void freezeActiveOrders(Long supplierId) {
        List<PurchaseOrder> activeOrders = purchaseOrderMapper.selectList(
                new LambdaQueryWrapper<PurchaseOrder>()
                        .eq(PurchaseOrder::getSupplierId, supplierId)
                        .in(PurchaseOrder::getStatus, "draft", "pending_approval", "approved"));
        for (PurchaseOrder order : activeOrders) {
            PurchaseOrder frozen = new PurchaseOrder();
            frozen.setId(order.getId());
            frozen.setStatus("cancelled");
            frozen.setRemarks("Auto-cancelled: supplier blacklisted");
            purchaseOrderMapper.updateById(frozen);
        }
    }
}
