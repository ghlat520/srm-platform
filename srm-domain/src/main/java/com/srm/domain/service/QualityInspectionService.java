package com.srm.domain.service;

import com.srm.domain.entity.QualityInspection;

import java.util.List;

/**
 * Quality inspection service interface (FR-10).
 */
public interface QualityInspectionService {

    QualityInspection record(QualityInspection inspection);

    List<QualityInspection> findByGoodsReceivingId(Long receivingId);

    List<QualityInspection> findBySupplierId(Long supplierId);
}
