package com.srm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.srm.common.response.Result;
import com.srm.domain.entity.SysDept;
import com.srm.domain.entity.SysRole;
import com.srm.domain.entity.SysUser;
import com.srm.domain.mapper.SysRoleMapper;
import com.srm.domain.mapper.SysUserMapper;
import com.srm.domain.service.SysDeptService;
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
import java.util.Map;

/**
 * Department management REST API.
 */
@RestController
@RequestMapping("/api/v1/sys/depts")
@RequiredArgsConstructor
public class SysDeptController {

    private final SysDeptService sysDeptService;
    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;

    /**
     * GET /api/v1/sys/depts/tree — returns the full department tree.
     */
    @GetMapping("/tree")
    public Result<List<SysDept>> tree() {
        return Result.success(sysDeptService.tree());
    }

    /**
     * GET /api/v1/sys/depts/{id} — returns members of the department.
     * Frontend expects: [{realName, username, roles: [{id, name}], status}]
     */
    @GetMapping("/{id}")
    public Result<List<Map<String, Object>>> get(@PathVariable Long id) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getDeptId, id);
        List<SysUser> users = sysUserMapper.selectList(wrapper);

        List<Map<String, Object>> members = users.stream().map(u -> {
            List<SysRole> roles = sysRoleMapper.selectRolesByUserId(u.getId());
            List<Map<String, Object>> roleList = roles.stream()
                    .map(r -> Map.<String, Object>of("id", r.getId(), "name", r.getRoleName()))
                    .toList();
            return Map.<String, Object>of(
                    "id", u.getId(),
                    "realName", u.getNickname() != null ? u.getNickname() : u.getUsername(),
                    "username", u.getUsername(),
                    "roles", roleList,
                    "status", u.getStatus() != null ? u.getStatus() : 0
            );
        }).toList();
        return Result.success(members);
    }

    @PostMapping
    public Result<SysDept> create(@Valid @RequestBody SysDept dept) {
        return Result.success(sysDeptService.create(dept));
    }

    @PutMapping("/{id}")
    public Result<SysDept> update(@PathVariable Long id, @Valid @RequestBody SysDept dept) {
        dept.setId(id);
        return Result.success(sysDeptService.update(dept));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysDeptService.softDelete(id);
        return Result.success();
    }
}
