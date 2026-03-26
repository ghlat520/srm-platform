package com.srm.domain.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.domain.entity.SupplierQualification;

import java.util.List;

/**
 * Supplier qualification service interface.
 */
public interface SupplierQualificationService {

    SupplierQualification create(SupplierQualification qualification);

    SupplierQualification update(SupplierQualification qualification);

    SupplierQualification findById(Long id);

    Page<SupplierQualification> listBySupplierId(Long supplierId, int page, int limit);

    void delete(Long id);

    /**
     * Returns qualifications that expire within the given number of days.
     */
    List<SupplierQualification> findExpiringWithinDays(int days);
}
