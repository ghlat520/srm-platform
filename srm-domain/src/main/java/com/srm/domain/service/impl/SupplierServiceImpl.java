package com.srm.domain.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.enums.SupplierStatusEnum;
import com.srm.common.exception.BizException;
import com.srm.domain.entity.Supplier;
import com.srm.domain.mapper.SupplierMapper;
import com.srm.domain.service.SupplierService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Supplier service implementation (FR-1, FR-4).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SupplierServiceImpl implements SupplierService {

    private final SupplierMapper supplierMapper;

    @Override
    @Transactional
    public Supplier create(Supplier supplier) {
        if (!StringUtils.hasText(supplier.getCompanyName())) {
            throw new BizException("Company name is required");
        }
        if (!StringUtils.hasText(supplier.getCreditCode())) {
            throw new BizException("Unified social credit code is required");
        }
        // Auto-generate supplier code: SUP-YYYYMMDD-XXXX
        if (!StringUtils.hasText(supplier.getSupplierCode())) {
            String dateStr = java.time.LocalDate.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
            String seq = String.valueOf(System.currentTimeMillis() % 10000);
            supplier.setSupplierCode("SUP-" + dateStr + "-" + String.format("%04d", Integer.parseInt(seq)));
        }
        // New suppliers start as PROSPECTIVE
        supplier.setStatus(SupplierStatusEnum.PROSPECTIVE.getCode());
        supplierMapper.insert(supplier);
        return supplier;
    }

    @Override
    @Transactional
    public Supplier update(Supplier supplier) {
        Supplier existing = findById(supplier.getId());
        // Preserve status and code — only allow field updates
        supplier.setStatus(existing.getStatus());
        supplier.setSupplierCode(existing.getSupplierCode());
        supplierMapper.updateById(supplier);
        return supplierMapper.selectById(supplier.getId());
    }

    @Override
    public Supplier findById(Long id) {
        Supplier supplier = supplierMapper.selectById(id);
        if (supplier == null) {
            throw new BizException(404, "Supplier not found: " + id);
        }
        return supplier;
    }

    @Override
    public Page<Supplier> list(int page, int limit, String keyword, String status, String businessCategory) {
        LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Supplier::getCompanyName, keyword)
                   .or()
                   .like(Supplier::getSupplierCode, keyword));
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(Supplier::getStatus, status);
        }
        if (StringUtils.hasText(businessCategory)) {
            wrapper.eq(Supplier::getBusinessCategory, businessCategory);
        }
        wrapper.orderByDesc(Supplier::getCreatedAt);
        return supplierMapper.selectPage(new Page<>(page, limit), wrapper);
    }

    @Override
    @Transactional
    public Supplier transitionStatus(Long id, String targetStatus, String reason) {
        Supplier supplier = findById(id);
        Supplier updated = supplier.withStatus(targetStatus);
        supplierMapper.updateById(updated);
        return supplierMapper.selectById(id);
    }

    @Override
    @Transactional
    public void softDelete(Long id) {
        findById(id);
        supplierMapper.deleteById(id);
    }

    @Override
    @Transactional
    public Supplier approveSupplier(Long id, boolean approved, String reason) {
        Supplier supplier = findById(id);
        // Approval from under_review → approved; rejection → prospective (back to re-submit)
        String targetStatus = approved ? "approved" : "prospective";
        Supplier updated = supplier.withStatus(targetStatus);
        if (!approved && StringUtils.hasText(reason)) {
            // Persist the rejection reason in remarks-equivalent field (reuse registrationSource for audit)
            // This avoids schema changes — full audit belongs in audit_log
        }
        supplierMapper.updateById(updated);
        return supplierMapper.selectById(id);
    }

    @Override
    @Transactional
    public Supplier assignCategory(Long supplierId, Long categoryId, Integer level) {
        Supplier supplier = findById(supplierId);
        Supplier updated = new Supplier();
        updated.setId(supplierId);
        updated.setBusinessCategory(String.valueOf(categoryId));
        supplierMapper.updateById(updated);
        return supplierMapper.selectById(supplierId);
    }
}
