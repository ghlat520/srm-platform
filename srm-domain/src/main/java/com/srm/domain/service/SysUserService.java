package com.srm.domain.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.srm.domain.entity.SysUser;

/**
 * System user service interface.
 */
public interface SysUserService {

    /**
     * Registers a new user. Password will be BCrypt-encoded.
     */
    SysUser register(SysUser user);

    /**
     * Finds a user by username. Returns null if not found.
     */
    SysUser findByUsername(String username);

    /**
     * Finds a user by ID. Throws BizException if not found.
     */
    SysUser findById(Long id);

    /**
     * Updates user profile fields (not password).
     */
    SysUser update(SysUser user);

    /**
     * Changes a user's password. Validates old password before updating.
     */
    void changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * Enables or disables a user account.
     *
     * @param userId user ID
     * @param status 0 = enable, 1 = disable
     */
    void setStatus(Long userId, Integer status);

    /**
     * Soft-deletes a user.
     */
    void softDelete(Long id);

    /**
     * Paginated user list with optional keyword filter.
     */
    Page<SysUser> list(int page, int limit, String keyword, Long deptId);

    /**
     * Admin resets a user's password directly (no old password required).
     */
    void resetPassword(Long userId, String newPassword);

    /**
     * Assigns roles to a user, replacing existing assignments.
     */
    void assignRoles(Long userId, java.util.List<Long> roleIds);
}
