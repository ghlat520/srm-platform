package com.srm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.response.Result;
import com.srm.domain.entity.SysDict;
import com.srm.domain.service.SysDictService;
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
 * Data dictionary management REST API.
 */
@RestController
@RequestMapping("/api/v1/sys/dicts")
@RequiredArgsConstructor
public class SysDictController {

    private final SysDictService sysDictService;

    @GetMapping
    public Result<Page<SysDict>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String dictType) {
        return Result.success(sysDictService.list(page, size, dictType));
    }

    /**
     * GET /api/v1/sys/dicts/type/{dictType} — returns all entries for a given type.
     */
    @GetMapping("/type/{dictType}")
    public Result<List<SysDict>> findByType(@PathVariable String dictType) {
        return Result.success(sysDictService.findByType(dictType));
    }

    @GetMapping("/{id}")
    public Result<SysDict> get(@PathVariable Long id) {
        return Result.success(sysDictService.findById(id));
    }

    @PostMapping
    public Result<SysDict> create(@Valid @RequestBody SysDict dict) {
        return Result.success(sysDictService.create(dict));
    }

    @PutMapping("/{id}")
    public Result<SysDict> update(@PathVariable Long id, @Valid @RequestBody SysDict dict) {
        dict.setId(id);
        return Result.success(sysDictService.update(dict));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysDictService.softDelete(id);
        return Result.success();
    }
}
