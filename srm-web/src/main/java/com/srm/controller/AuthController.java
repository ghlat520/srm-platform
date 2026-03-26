package com.srm.controller;

import com.srm.common.dto.LoginRequest;
import com.srm.common.dto.LoginResponse;
import com.srm.common.dto.UserDTO;
import com.srm.common.exception.BizException;
import com.srm.common.response.Result;
import com.srm.config.JwtTokenProvider;
import com.srm.domain.entity.SysRole;
import com.srm.domain.entity.SysUser;
import com.srm.domain.service.SysMenuService;
import com.srm.domain.service.SysRoleService;
import com.srm.domain.service.SysUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Authentication REST API.
 * All endpoints under /auth/** are publicly accessible.
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final SysUserService sysUserService;
    private final SysRoleService sysRoleService;
    private final SysMenuService sysMenuService;

    /**
     * POST /auth/login — authenticates user and returns JWT tokens.
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(), request.getPassword()));
        } catch (BadCredentialsException ex) {
            throw new BizException(401, "Invalid username or password");
        }

        SysUser user = sysUserService.findByUsername(request.getUsername());
        String accessToken = jwtTokenProvider.generateAccessToken(user.getUsername());
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getUsername());

        List<SysRole> roles = sysRoleService.findByUserId(user.getId());
        List<String> permissions = sysMenuService.findPermsByUserId(user.getId());

        UserDTO userDTO = UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .email(user.getEmail())
                .phone(user.getPhone())
                .avatar(user.getAvatar())
                .status(user.getStatus())
                .deptId(user.getDeptId())
                .roles(roles.stream().map(SysRole::getRoleKey).collect(Collectors.toList()))
                .createdAt(user.getCreatedAt())
                .build();

        LoginResponse response = LoginResponse.builder()
                .token(accessToken)
                .refreshToken(refreshToken)
                .userInfo(userDTO)
                .permissions(permissions)
                .build();

        return Result.success(response);
    }

    /**
     * POST /auth/register — registers a new user account.
     */
    @PostMapping("/register")
    public Result<UserDTO> register(@Valid @RequestBody SysUser user) {
        SysUser created = sysUserService.register(user);
        UserDTO dto = UserDTO.builder()
                .id(created.getId())
                .username(created.getUsername())
                .nickname(created.getNickname())
                .email(created.getEmail())
                .phone(created.getPhone())
                .status(created.getStatus())
                .createdAt(created.getCreatedAt())
                .build();
        return Result.success(dto);
    }

    /**
     * POST /auth/refresh — issues a new access token from a valid refresh token.
     */
    @PostMapping("/refresh")
    public Result<LoginResponse> refresh(@RequestParam String refreshToken) {
        if (!jwtTokenProvider.isValid(refreshToken)) {
            throw new BizException(401, "Invalid or expired refresh token");
        }
        String username = jwtTokenProvider.getUsername(refreshToken);
        String newAccessToken = jwtTokenProvider.generateAccessToken(username);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(username);

        LoginResponse response = LoginResponse.builder()
                .token(newAccessToken)
                .refreshToken(newRefreshToken)
                .build();
        return Result.success(response);
    }
}
