package com.srm.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.srm.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * System user entity.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    /** Login username — unique */
    private String username;

    /** BCrypt hashed password */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    /** Display name */
    private String nickname;

    /** Email address */
    private String email;

    /** Phone number */
    private String phone;

    /** Avatar URL */
    private String avatar;

    /**
     * Account status: 0 = normal, 1 = disabled.
     */
    private Integer status;

    /** Department ID (FK to sys_dept) */
    private Long deptId;
}
