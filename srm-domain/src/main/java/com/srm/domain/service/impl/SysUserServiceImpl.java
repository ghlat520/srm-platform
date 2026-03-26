package com.srm.domain.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.common.exception.BizException;
import com.srm.domain.entity.SysUser;
import com.srm.domain.entity.SysUserRole;
import com.srm.domain.mapper.SysUserMapper;
import com.srm.domain.mapper.SysUserRoleMapper;
import com.srm.domain.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * System user service implementation.
 */
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl implements SysUserService {

    private final SysUserMapper sysUserMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public SysUser register(SysUser user) {
        if (!StringUtils.hasText(user.getUsername())) {
            throw new BizException("Username is required");
        }
        if (!StringUtils.hasText(user.getPassword())) {
            throw new BizException("Password is required");
        }
        if (findByUsername(user.getUsername()) != null) {
            throw new BizException(409, "Username already exists: " + user.getUsername());
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(0);
        sysUserMapper.insert(user);
        return user;
    }

    @Override
    public SysUser findByUsername(String username) {
        return sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, username));
    }

    @Override
    public SysUser findById(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BizException(404, "User not found: " + id);
        }
        return user;
    }

    @Override
    @Transactional
    public SysUser update(SysUser user) {
        findById(user.getId());
        // Password must be changed through changePassword(), not here
        user.setPassword(null);
        sysUserMapper.updateById(user);
        return findById(user.getId());
    }

    @Override
    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        SysUser user = findById(userId);
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BizException(400, "Current password is incorrect");
        }
        if (!StringUtils.hasText(newPassword) || newPassword.length() < 6) {
            throw new BizException(400, "New password must be at least 6 characters");
        }
        sysUserMapper.update(null,
                new LambdaUpdateWrapper<SysUser>()
                        .eq(SysUser::getId, userId)
                        .set(SysUser::getPassword, passwordEncoder.encode(newPassword)));
    }

    @Override
    @Transactional
    public void setStatus(Long userId, Integer status) {
        findById(userId);
        sysUserMapper.update(null,
                new LambdaUpdateWrapper<SysUser>()
                        .eq(SysUser::getId, userId)
                        .set(SysUser::getStatus, status));
    }

    @Override
    @Transactional
    public void softDelete(Long id) {
        findById(id);
        sysUserMapper.deleteById(id);
    }

    @Override
    public Page<SysUser> list(int page, int limit, String keyword, Long deptId) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(SysUser::getUsername, keyword)
                   .or()
                   .like(SysUser::getNickname, keyword)
                   .or()
                   .like(SysUser::getEmail, keyword);
        }
        if (deptId != null) {
            wrapper.eq(SysUser::getDeptId, deptId);
        }
        wrapper.orderByDesc(SysUser::getCreatedAt);
        return sysUserMapper.selectPage(new Page<>(page, limit), wrapper);
    }

    @Override
    @Transactional
    public void resetPassword(Long userId, String newPassword) {
        findById(userId);
        if (!StringUtils.hasText(newPassword) || newPassword.length() < 6) {
            throw new BizException(400, "New password must be at least 6 characters");
        }
        sysUserMapper.update(null,
                new LambdaUpdateWrapper<SysUser>()
                        .eq(SysUser::getId, userId)
                        .set(SysUser::getPassword, passwordEncoder.encode(newPassword)));
    }

    @Override
    @Transactional
    public void assignRoles(Long userId, List<Long> roleIds) {
        findById(userId);
        // Remove existing assignments
        sysUserRoleMapper.delete(
                new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, userId));
        // Insert new assignments
        if (roleIds != null) {
            roleIds.forEach(roleId -> {
                SysUserRole userRole = SysUserRole.builder()
                        .userId(userId)
                        .roleId(roleId)
                        .build();
                sysUserRoleMapper.insert(userRole);
            });
        }
    }
}
