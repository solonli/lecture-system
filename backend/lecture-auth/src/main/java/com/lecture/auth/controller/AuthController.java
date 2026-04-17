package com.lecture.auth.controller;

import com.lecture.auth.dto.ChangePasswordDTO;
import com.lecture.auth.dto.RefreshTokenDTO;
import com.lecture.auth.dto.TokenDTO;
import com.lecture.auth.dto.UserInfoVO;
import com.lecture.auth.service.AuthService;
import com.lecture.common.constant.CommonConstant;
import com.lecture.common.dto.LoginDTO;
import com.lecture.common.dto.RegisterDTO;
import com.lecture.common.exception.BusinessException;
import com.lecture.common.result.R;
import com.lecture.common.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 认证Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * JWT密钥
     */
    private static final String JWT_SECRET = "lecture-system-jwt-secret-key-2024-must-be-at-least-256-bits-long-for-hs256";

    /**
     * 登录
     */
    @PostMapping("/login")
    public R<TokenDTO> login(@Valid @RequestBody LoginDTO loginDTO, HttpServletRequest request) {
        String ip = getClientIp(request);
        TokenDTO tokenDTO = authService.login(loginDTO, ip);
        return R.ok(tokenDTO);
    }

    /**
     * 注册
     */
    @PostMapping("/register")
    public R<Void> register(@Valid @RequestBody RegisterDTO registerDTO) {
        authService.register(registerDTO);
        return R.ok("注册成功", null);
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public R<Void> logout(HttpServletRequest request) {
        String token = extractToken(request);
        if (token != null) {
            authService.logout(token);
        }
        return R.ok();
    }

    /**
     * 刷新Token
     */
    @PostMapping("/refresh")
    public R<TokenDTO> refresh(@Valid @RequestBody RefreshTokenDTO refreshTokenDTO) {
        TokenDTO tokenDTO = authService.refresh(refreshTokenDTO.getRefreshToken());
        return R.ok(tokenDTO);
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public R<Void> changePassword(@Valid @RequestBody ChangePasswordDTO changePasswordDTO,
                                  HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        if (userId == null) {
            throw new BusinessException(BusinessException.ErrorCode.UNAUTHORIZED);
        }
        authService.changePassword(userId, changePasswordDTO);
        return R.ok("密码修改成功", null);
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/info")
    public R<UserInfoVO> getCurrentUser(HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        if (userId == null) {
            throw new BusinessException(BusinessException.ErrorCode.UNAUTHORIZED);
        }
        UserInfoVO userInfo = authService.getCurrentUser(userId);
        return R.ok(userInfo);
    }

    /**
     * 从请求中获取用户ID
     */
    private Long getUserIdFromRequest(HttpServletRequest request) {
        // 优先从Header中获取（网关转发过来的）
        String userIdStr = request.getHeader(CommonConstant.HEADER_USER_ID);
        if (userIdStr != null && !userIdStr.isEmpty()) {
            try {
                return Long.parseLong(userIdStr);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        // 从Token中解析
        String token = extractToken(request);
        if (token != null) {
            try {
                return JwtUtils.getUserId(JWT_SECRET, token);
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }

    /**
     * 提取Token
     */
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    /**
     * 获取客户端IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
