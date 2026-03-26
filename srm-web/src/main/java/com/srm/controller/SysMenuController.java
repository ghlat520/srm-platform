package com.srm.controller;

import com.srm.common.response.Result;
import com.srm.domain.entity.SysMenu;
import com.srm.domain.service.SysMenuService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * System menu management REST API.
 */
@RestController
@RequestMapping("/api/v1/sys/menus")
@RequiredArgsConstructor
public class SysMenuController {

    private final SysMenuService sysMenuService;

    /**
     * GET /api/v1/sys/menus/tree — returns the full menu tree.
     */
    @GetMapping("/tree")
    public Result<List<SysMenu>> tree() {
        return Result.success(sysMenuService.tree());
    }

    @GetMapping("/{id}")
    public Result<SysMenu> get(@PathVariable Long id) {
        return Result.success(sysMenuService.findById(id));
    }

    @PostMapping
    public Result<SysMenu> create(@Valid @RequestBody SysMenu menu) {
        return Result.success(sysMenuService.create(menu));
    }

    @PutMapping("/{id}")
    public Result<SysMenu> update(@PathVariable Long id, @Valid @RequestBody SysMenu menu) {
        menu.setId(id);
        return Result.success(sysMenuService.update(menu));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysMenuService.softDelete(id);
        return Result.success();
    }
}
