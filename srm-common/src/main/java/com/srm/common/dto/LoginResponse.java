package com.srm.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * Login response DTO containing JWT tokens and user info.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** JWT access token */
    private String token;

    /** JWT refresh token */
    private String refreshToken;

    /** Authenticated user info (no password) */
    private UserDTO userInfo;

    /** User's permission codes */
    private List<String> permissions;
}
