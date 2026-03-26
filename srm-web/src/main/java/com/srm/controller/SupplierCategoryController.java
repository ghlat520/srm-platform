package com.srm.controller;

import com.srm.common.response.Result;
import com.srm.domain.entity.SupplierCategory;
import com.srm.domain.service.SupplierCategoryService;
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
 * Supplier category REST API — tree CRUD.
 */
@RestController
@RequestMapping("/api/v1/supplier-categories")
@RequiredArgsConstructor
public class SupplierCategoryController {

    private final SupplierCategoryService categoryService;

    @GetMapping
    public Result<List<SupplierCategory>> listAll() {
        return Result.success(categoryService.listAll());
    }

    @GetMapping("/children")
    public Result<List<SupplierCategory>> listChildren(
            @RequestParam(defaultValue = "0") Long parentId) {
        return Result.success(categoryService.listChildren(parentId));
    }

    @GetMapping("/{id}")
    public Result<SupplierCategory> get(@PathVariable Long id) {
        return Result.success(categoryService.findById(id));
    }

    @PostMapping
    public Result<SupplierCategory> create(@Valid @RequestBody SupplierCategory category) {
        return Result.success(categoryService.create(category));
    }

    @PutMapping("/{id}")
    public Result<SupplierCategory> update(
            @PathVariable Long id,
            @Valid @RequestBody SupplierCategory category) {
        category.setId(id);
        return Result.success(categoryService.update(category));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.success();
    }

    /**
     * Assigns a supplier to a category with a tier level.
     */
    @PostMapping("/assign")
    public Result<Void> assign(
            @RequestParam Long supplierId,
            @RequestParam Long categoryId,
            @RequestParam(defaultValue = "1") Integer level) {
        categoryService.assignToSupplier(supplierId, categoryId, level);
        return Result.success();
    }
}
