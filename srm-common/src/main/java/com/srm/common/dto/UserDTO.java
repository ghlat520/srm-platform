package com.srm.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * User data transfer object — excludes password field.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String username;

    private String nickname;

    private String email;

    private String phone;

    private String avatar;

    /** 0 = normal, 1 = disabled */
    private Integer status;

    private Long deptId;

    private String deptName;

    private List<String> roles;

    private LocalDateTime createdAt;
}
