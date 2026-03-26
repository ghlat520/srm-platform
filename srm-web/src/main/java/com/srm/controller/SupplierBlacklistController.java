package com.srm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.response.Result;
import com.srm.domain.entity.SupplierBlacklist;
import com.srm.domain.service.SupplierBlacklistService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Supplier blacklist REST API — blacklist / release + associated order freeze.
 */
@RestController
@RequestMapping("/api/v1/supplier-blacklist")
@RequiredArgsConstructor
public class SupplierBlacklistController {

    private final SupplierBlacklistService blacklistService;

    @GetMapping
    public Result<Page<SupplierBlacklist>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status) {
        return Result.success(blacklistService.list(page, size, status));
    }

    @GetMapping("/supplier/{supplierId}/active")
    public Result<SupplierBlacklist> activeEntry(@PathVariable Long supplierId) {
        return Result.success(blacklistService.findActiveBySupplier(supplierId));
    }

    /**
     * Adds a supplier to the blacklist and freezes active orders.
     */
    @PostMapping("/blacklist")
    public Result<SupplierBlacklist> blacklist(
            @RequestParam Long supplierId,
            @RequestParam String reason,
            @RequestParam String operator) {
        return Result.success(blacklistService.blacklist(supplierId, reason, operator));
    }

    /**
     * Releases the active blacklist entry for a supplier.
     */
    @PostMapping("/release")
    public Result<SupplierBlacklist> release(
            @RequestParam Long supplierId,
            @RequestParam String operator) {
        return Result.success(blacklistService.release(supplierId, operator));
    }
}
