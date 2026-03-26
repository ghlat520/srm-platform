package com.srm.domain.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.exception.BizException;
import com.srm.domain.entity.SupplierQualification;
import com.srm.domain.mapper.SupplierQualificationMapper;
import com.srm.domain.service.SupplierQualificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Supplier qualification service implementation.
 */
@Service
@RequiredArgsConstructor
public class SupplierQualificationServiceImpl implements SupplierQualificationService {

    private final SupplierQualificationMapper qualificationMapper;

    @Override
    @Transactional
    public SupplierQualification create(SupplierQualification qualification) {
        if (qualification.getSupplierId() == null) {
            throw new BizException("Supplier ID is required");
        }
        if (qualification.getCertNo() == null || qualification.getCertNo().isBlank()) {
            throw new BizException("Certificate number is required");
        }
        qualification.setStatus("valid");
        qualificationMapper.insert(qualification);
        return qualification;
    }

    @Override
    @Transactional
    public SupplierQualification update(SupplierQualification qualification) {
        findById(qualification.getId());
        qualificationMapper.updateById(qualification);
        return qualificationMapper.selectById(qualification.getId());
    }

    @Override
    public SupplierQualification findById(Long id) {
        SupplierQualification qual = qualificationMapper.selectById(id);
        if (qual == null) {
            throw new BizException(404, "Supplier qualification not found: " + id);
        }
        return qual;
    }

    @Override
    public Page<SupplierQualification> listBySupplierId(Long supplierId, int page, int limit) {
        LambdaQueryWrapper<SupplierQualification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierQualification::getSupplierId, supplierId)
               .orderByDesc(SupplierQualification::getCreatedAt);
        return qualificationMapper.selectPage(new Page<>(page, limit), wrapper);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        findById(id);
        qualificationMapper.deleteById(id);
    }

    @Override
    public List<SupplierQualification> findExpiringWithinDays(int days) {
        LocalDate now = LocalDate.now();
        LocalDate threshold = now.plusDays(days);
        return qualificationMapper.selectList(
                new LambdaQueryWrapper<SupplierQualification>()
                        .eq(SupplierQualification::getStatus, "valid")
                        .isNotNull(SupplierQualification::getExpiryDate)
                        .le(SupplierQualification::getExpiryDate, threshold)
                        .ge(SupplierQualification::getExpiryDate, now)
                        .orderByAsc(SupplierQualification::getExpiryDate));
    }
}
