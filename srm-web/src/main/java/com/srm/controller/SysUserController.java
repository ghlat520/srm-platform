package com.srm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.dto.UserDTO;
import com.srm.common.response.Result;
import com.srm.domain.entity.SysUser;
import com.srm.domain.service.SysUserService;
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
import java.util.Map;

/**
 * System user management REST API.
 */
@RestController
@RequestMapping("/api/v1/sys/users")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService sysUserService;

    @GetMapping
    public Result<Page<SysUser>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long deptId) {
        return Result.success(sysUserService.list(page, size, keyword, deptId));
    }

    @GetMapping("/{id}")
    public Result<SysUser> get(@PathVariable Long id) {
        return Result.success(sysUserService.findById(id));
    }

    @PostMapping
    public Result<SysUser> create(@Valid @RequestBody SysUser user) {
        return Result.success(sysUserService.register(user));
    }

    @PutMapping("/{id}")
    public Result<SysUser> update(@PathVariable Long id, @Valid @RequestBody SysUser user) {
        user.setId(id);
        return Result.success(sysUserService.update(user));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysUserService.softDelete(id);
        return Result.success();
    }

    @PostMapping("/{id}/status")
    public Result<Void> setStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Object statusObj = body.get("status");
        Integer status;
        if (statusObj instanceof Number) {
            status = ((Number) statusObj).intValue();
        } else {
            status = "active".equals(String.valueOf(statusObj)) ? 0 : 1;
        }
        sysUserService.setStatus(id, status);
        return Result.success();
    }

    @PostMapping("/{id}/password")
    public Result<Void> changePassword(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        sysUserService.changePassword(id, body.get("oldPassword"), body.get("newPassword"));
        return Result.success();
    }

    @PutMapping("/{id}/password")
    public Result<Void> resetPassword(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        sysUserService.resetPassword(id, body.get("password"));
        return Result.success();
    }

    @PostMapping("/{id}/roles")
    public Result<Void> assignRoles(@PathVariable Long id, @RequestBody List<Long> roleIds) {
        sysUserService.assignRoles(id, roleIds);
        return Result.success();
    }
}
