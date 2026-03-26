package com.srm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.response.Result;
import com.srm.domain.entity.ReturnOrder;
import com.srm.domain.service.ReturnOrderService;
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
 * Return order REST API.
 */
@RestController
@RequestMapping("/api/v1/return-orders")
@RequiredArgsConstructor
public class ReturnOrderController {

    private final ReturnOrderService returnOrderService;

    @GetMapping
    public Result<Page<ReturnOrder>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long supplierId) {
        return Result.success(returnOrderService.list(page, size, status, supplierId));
    }

    @GetMapping("/{id}")
    public Result<ReturnOrder> get(@PathVariable Long id) {
        return Result.success(returnOrderService.findById(id));
    }

    @PostMapping
    public Result<ReturnOrder> create(@Valid @RequestBody ReturnOrder returnOrder) {
        return Result.success(returnOrderService.create(returnOrder));
    }

    @PostMapping("/{id}/approve")
    public Result<ReturnOrder> approve(@PathVariable Long id) {
        return Result.success(returnOrderService.approve(id));
    }

    @PostMapping("/{id}/reject")
    public Result<ReturnOrder> reject(
            @PathVariable Long id,
            @RequestParam String reason) {
        return Result.success(returnOrderService.reject(id, reason));
    }

    @PostMapping("/{id}/ship")
    public Result<ReturnOrder> ship(@PathVariable Long id) {
        return Result.success(returnOrderService.markShipped(id));
    }

    @PostMapping("/{id}/complete")
    public Result<ReturnOrder> complete(@PathVariable Long id) {
        return Result.success(returnOrderService.complete(id));
    }
}
