package com.srm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.response.Result;
import com.srm.domain.entity.QualityAlert;
import com.srm.domain.entity.QualityInspection;
import com.srm.domain.mapper.QualityAlertMapper;
import com.srm.domain.mapper.QualityInspectionMapper;
import com.srm.domain.service.QualityInspectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/quality-inspections")
@RequiredArgsConstructor
public class QualityInspectionController {

    private final QualityInspectionService qualityInspectionService;
    private final QualityInspectionMapper qualityInspectionMapper;
    private final QualityAlertMapper qualityAlertMapper;

    @GetMapping
    public Result<Page<QualityInspection>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<QualityInspection> p = qualityInspectionMapper.selectPage(new Page<>(page, size), null);
        return Result.success(p);
    }

    @PostMapping
    public Result<QualityInspection> record(@Valid @RequestBody QualityInspection inspection) {
        return Result.success(qualityInspectionService.record(inspection));
    }

    @GetMapping("/by-receiving/{receivingId}")
    public Result<List<QualityInspection>> listByReceiving(@PathVariable Long receivingId) {
        return Result.success(qualityInspectionService.findByGoodsReceivingId(receivingId));
    }

    @GetMapping("/by-supplier/{supplierId}")
    public Result<List<QualityInspection>> listBySupplier(@PathVariable Long supplierId) {
        return Result.success(qualityInspectionService.findBySupplierId(supplierId));
    }

    @GetMapping("/alerts")
    public Result<List<QualityAlert>> alerts(
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) String status) {
        LambdaQueryWrapper<QualityAlert> wrapper = new LambdaQueryWrapper<>();
        if (supplierId != null) {
            wrapper.eq(QualityAlert::getSupplierId, supplierId);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(QualityAlert::getStatus, status);
        }
        wrapper.orderByDesc(QualityAlert::getCreatedAt);
        return Result.success(qualityAlertMapper.selectList(wrapper));
    }
}
