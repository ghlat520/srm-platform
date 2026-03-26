package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.srm.common.entity.BaseEntity;
import com.srm.common.enums.InspectionResultEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * Quality inspection record entity (FR-10).
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("srm_quality_inspection")
public class QualityInspection extends BaseEntity {

    private Long goodsReceivingId;
    private Long materialId;
    private Long supplierId;

    /** Result: pass / fail / conditional_accept */
    private String result;

    /** Defect level: critical / major / minor */
    private String defectLevel;

    /** Disposition: accept / reject / return_to_supplier / rework */
    private String disposition;

    private String inspectorId;
    private LocalDate inspectionDate;
    private String remarks;

    /** JSON-serialized checklist results */
    private String checklistJson;
}
