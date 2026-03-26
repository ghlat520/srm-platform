package com.srm.domain.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.srm.common.exception.BizException;
import com.srm.domain.entity.QualityAlert;
import com.srm.domain.entity.QualityInspection;
import com.srm.domain.mapper.QualityAlertMapper;
import com.srm.domain.mapper.QualityInspectionMapper;
import com.srm.domain.service.QualityInspectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QualityInspectionServiceImpl implements QualityInspectionService {

    private static final BigDecimal PASS_RATE_THRESHOLD = new BigDecimal("90.00");

    private final QualityInspectionMapper qualityInspectionMapper;
    private final QualityAlertMapper qualityAlertMapper;

    @Override
    @Transactional
    public QualityInspection record(QualityInspection inspection) {
        if (!StringUtils.hasText(inspection.getResult())) {
            throw new BizException("Inspection result is required");
        }
        if (!StringUtils.hasText(inspection.getDisposition())) {
            throw new BizException("Disposition is required");
        }
        qualityInspectionMapper.insert(inspection);

        // Check quality threshold for supplier
        if (inspection.getSupplierId() != null) {
            checkQualityThreshold(inspection);
        }

        return inspection;
    }

    @Override
    public List<QualityInspection> findByGoodsReceivingId(Long receivingId) {
        return qualityInspectionMapper.selectList(
                new LambdaQueryWrapper<QualityInspection>()
                        .eq(QualityInspection::getGoodsReceivingId, receivingId));
    }

    @Override
    public List<QualityInspection> findBySupplierId(Long supplierId) {
        return qualityInspectionMapper.selectList(
                new LambdaQueryWrapper<QualityInspection>()
                        .eq(QualityInspection::getSupplierId, supplierId)
                        .orderByDesc(QualityInspection::getCreatedAt));
    }

    private void checkQualityThreshold(QualityInspection inspection) {
        List<QualityInspection> recent = qualityInspectionMapper.selectList(
                new LambdaQueryWrapper<QualityInspection>()
                        .eq(QualityInspection::getSupplierId, inspection.getSupplierId())
                        .orderByDesc(QualityInspection::getCreatedAt)
                        .last("LIMIT 20"));
        if (recent.size() < 5) {
            return; // Not enough data for threshold calculation
        }
        long passCount = recent.stream().filter(i -> "pass".equals(i.getResult())).count();
        BigDecimal passRate = BigDecimal.valueOf(passCount * 100)
                .divide(BigDecimal.valueOf(recent.size()), 2, RoundingMode.HALF_UP);

        if (passRate.compareTo(PASS_RATE_THRESHOLD) < 0) {
            QualityAlert alert = new QualityAlert();
            alert.setSupplierId(inspection.getSupplierId());
            alert.setAlertType("pass_rate_low");
            alert.setMessage(String.format("Supplier pass rate %.2f%% below threshold %.2f%% (last %d inspections)",
                    passRate, PASS_RATE_THRESHOLD, recent.size()));
            alert.setPassRate(passRate);
            alert.setThreshold(PASS_RATE_THRESHOLD);
            alert.setStatus("open");
            qualityAlertMapper.insert(alert);
        }

        // Critical defect alert
        if ("critical".equals(inspection.getDefectLevel())) {
            QualityAlert alert = new QualityAlert();
            alert.setSupplierId(inspection.getSupplierId());
            alert.setAlertType("critical_defect");
            alert.setMessage("Critical defect detected in inspection");
            alert.setStatus("open");
            qualityAlertMapper.insert(alert);
        }
    }
}
