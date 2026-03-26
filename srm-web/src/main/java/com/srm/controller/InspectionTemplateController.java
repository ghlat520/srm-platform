package com.srm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.response.Result;
import com.srm.domain.entity.InspectionItem;
import com.srm.domain.entity.InspectionTemplate;
import com.srm.domain.service.InspectionTemplateService;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Inspection template REST API.
 */
@RestController
@RequestMapping("/api/v1/inspection-templates")
@RequiredArgsConstructor
public class InspectionTemplateController {

    private final InspectionTemplateService templateService;

    @GetMapping
    public Result<Page<InspectionTemplate>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status) {
        return Result.success(templateService.list(page, size, status));
    }

    @GetMapping("/{id}")
    public Result<InspectionTemplate> get(@PathVariable Long id) {
        return Result.success(templateService.findById(id));
    }

    @GetMapping("/{id}/items")
    public Result<List<InspectionItem>> items(@PathVariable Long id) {
        return Result.success(templateService.findItems(id));
    }

    /**
     * Finds the active template that matches the given material category.
     */
    @GetMapping("/match")
    public Result<InspectionTemplate> match(@RequestParam Long materialCategoryId) {
        return Result.success(templateService.matchByMaterialCategory(materialCategoryId));
    }

    @PostMapping
    public Result<InspectionTemplate> create(@Valid @RequestBody TemplateCreateRequest request) {
        return Result.success(templateService.create(request.getTemplate(), request.getItems()));
    }

    @PostMapping("/{id}/activate")
    public Result<Void> activate(@PathVariable Long id) {
        templateService.activate(id);
        return Result.success();
    }

    @PostMapping("/{id}/deprecate")
    public Result<Void> deprecate(@PathVariable Long id) {
        templateService.deprecate(id);
        return Result.success();
    }

    /**
     * Request body wrapping template header and its inspection items.
     */
    @Data
    public static class TemplateCreateRequest {
        private InspectionTemplate template;
        private List<InspectionItem> items;
    }
}
