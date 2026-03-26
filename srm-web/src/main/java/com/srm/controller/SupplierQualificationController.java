package com.srm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.response.Result;
import com.srm.domain.entity.SupplierQualification;
import com.srm.domain.service.SupplierQualificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Supplier qualification REST API.
 */
@RestController
@RequestMapping("/api/v1/supplier-qualifications")
@RequiredArgsConstructor
public class SupplierQualificationController {

    private final SupplierQualificationService qualificationService;

    @GetMapping
    public Result<Page<SupplierQualification>> list(
            @RequestParam Long supplierId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(qualificationService.listBySupplierId(supplierId, page, size));
    }

    @GetMapping("/{id}")
    public Result<SupplierQualification> get(@PathVariable Long id) {
        return Result.success(qualificationService.findById(id));
    }

    @PostMapping
    public Result<SupplierQualification> create(@Valid @RequestBody SupplierQualification qualification) {
        return Result.success(qualificationService.create(qualification));
    }

    @PutMapping("/{id}")
    public Result<SupplierQualification> update(
            @PathVariable Long id,
            @Valid @RequestBody SupplierQualification qualification) {
        qualification.setId(id);
        return Result.success(qualificationService.update(qualification));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        qualificationService.delete(id);
        return Result.success();
    }

    /**
     * Returns qualifications expiring within the given number of days (default 30).
     */
    @GetMapping("/expiring")
    public Result<List<SupplierQualification>> expiring(
            @RequestParam(defaultValue = "30") int days) {
        return Result.success(qualificationService.findExpiringWithinDays(days));
    }
}
