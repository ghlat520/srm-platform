package com.srm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.response.Result;
import com.srm.domain.entity.PurchaseOrder;
import com.srm.domain.entity.PurchaseRequisition;
import com.srm.domain.service.PurchaseRequisitionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Purchase requisition REST API.
 */
@RestController
@RequestMapping("/api/v1/purchase-requisitions")
@RequiredArgsConstructor
public class PurchaseRequisitionController {

    private final PurchaseRequisitionService requisitionService;

    @GetMapping
    public Result<Page<PurchaseRequisition>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long deptId) {
        return Result.success(requisitionService.list(page, size, status, deptId));
    }

    @GetMapping("/{id}")
    public Result<PurchaseRequisition> get(@PathVariable Long id) {
        return Result.success(requisitionService.findById(id));
    }

    @PostMapping
    public Result<PurchaseRequisition> create(@Valid @RequestBody PurchaseRequisition requisition) {
        return Result.success(requisitionService.create(requisition));
    }

    @PostMapping("/{id}/submit")
    public Result<PurchaseRequisition> submit(@PathVariable Long id) {
        return Result.success(requisitionService.submit(id));
    }

    @PostMapping("/{id}/approve")
    public Result<PurchaseRequisition> approve(@PathVariable Long id) {
        return Result.success(requisitionService.approve(id));
    }

    @PostMapping("/{id}/cancel")
    public Result<PurchaseRequisition> cancel(
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {
        return Result.success(requisitionService.cancel(id, reason));
    }

    /**
     * Converts an approved requisition into a purchase order.
     */
    @PostMapping("/{id}/convert")
    public Result<PurchaseOrder> convert(
            @PathVariable Long id,
            @RequestParam Long supplierId) {
        return Result.success(requisitionService.convertToOrder(id, supplierId));
    }
}
