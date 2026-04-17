package com.lecture.auth.service.impl;

import com.lecture.auth.dto.ChangePasswordDTO;
import com.lecture.auth.dto.TokenDTO;
import com.lecture.auth.dto.UserInfoVO;
import com.lecture.auth.feign.UserFeignClient;
import com.lecture.auth.service.AuthService;
import com.lecture.common.constant.CommonConstant;
import com.lecture.common.dto.LoginDTO;
import com.lecture.common.dto.RegisterDTO;
import com.lecture.common.enums.UserRole;
import com.lecture.common.exception.BusinessException;
import com.lecture.common.result.R;
import com.lecture.common.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserFeignClient userFeignClient;
    private final StringRedisTemplate stringRedisTemplate;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    /**
     * JWT密钥
     */
    private static final String JWT_SECRET = "lecture-system-jwt-secret-key-2024-must-be-at-least-256-bits-long-for-hs256";

    /**
     * AccessToken过期时间: 2小时
     */
    private static final long ACCESS_TOKEN_EXPIRATION = 2 * 60 * 60 * 1000L;

    /**
     * RefreshToken过期时间: 7天
     */
    private static final long REFRESH_TOKEN_EXPIRATION = 7 * 24 * 60 * 60 * 1000L;

    @Override
    public TokenDTO login(LoginDTO loginDTO, String ip) {
        // 1. 通过Feign查询用户
        R<Map<String, Object>> userResult = userFeignClient.getUserByUsername(loginDTO.getUsername());
        if (userResult == null || !userResult.isSuccess() || userResult.getData() == null) {
            throw new BusinessException(BusinessException.ErrorCode.USER_PASSWORD_ERROR);
        }

        Map<String, Object> userMap = userResult.getData();
        Long userId = toLong(userMap.get("id"));
        String password = (String) userMap.get("password");
        Integer status = toInteger(userMap.get("status"));
        String username = (String) userMap.get("username");
        String role = (String) userMap.get("role");

        // 2. 验证密码
        if (!bCryptPasswordEncoder.matches(loginDTO.getPassword(), password)) {
            throw new BusinessException(BusinessException.ErrorCode.USER_PASSWORD_ERROR);
        }

        // 3. 检查用户状态
        if (status != null && status == CommonConstant.STATUS_DISABLED) {
            throw new BusinessException(BusinessException.ErrorCode.USER_DISABLED);
        }

        // 4. 生成Token
        TokenDTO tokenDTO = generateTokenPair(userId, username, role);

        // 5. 存Redis
        String accessTokenKey = CommonConstant.REDIS_TOKEN_PREFIX + userId;
        stringRedisTemplate.opsForValue().set(accessTokenKey, tokenDTO.getAccessToken(),
                ACCESS_TOKEN_EXPIRATION, TimeUnit.MILLISECONDS);

        String refreshTokenKey = CommonConstant.REDIS_TOKEN_PREFIX + "refresh:" + userId;
        stringRedisTemplate.opsForValue().set(refreshTokenKey, tokenDTO.getRefreshToken(),
                REFRESH_TOKEN_EXPIRATION, TimeUnit.MILLISECONDS);

        // 6. 记录登录信息
        try {
            userFeignClient.recordLogin(userId, ip);
        } catch (Exception e) {
            log.warn("记录登录信息失败: {}", e.getMessage());
        }

        log.info("用户登录成功, userId={}, username={}, ip={}", userId, username, ip);
        return tokenDTO;
    }

    @Override
    public void register(RegisterDTO registerDTO) {
        // 1. 校验两次密码一致
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }

        // 2. 检查用户名是否已存在
        R<Map<String, Object>> existUser = userFeignClient.getUserByUsername(registerDTO.getUsername());
        if (existUser != null && existUser.isSuccess() && existUser.getData() != null) {
            throw new BusinessException(BusinessException.ErrorCode.USER_ALREADY_EXISTS);
        }

        // 3. 检查手机号是否已注册
        if (StringUtils.hasText(registerDTO.getPhone())) {
            R<Map<String, Object>> phoneUser = userFeignClient.getUserByPhone(registerDTO.getPhone());
            if (phoneUser != null && phoneUser.isSuccess() && phoneUser.getData() != null) {
                throw new BusinessException(BusinessException.ErrorCode.USER_PHONE_EXISTS);
            }
        }

        // 4. TODO: 验证验证码（从Redis中获取验证码进行比对）
        // String captchaKey = CommonConstant.REDIS_CAPTCHA_PREFIX + registerDTO.getCaptchaKey();
        // String cachedCaptcha = stringRedisTemplate.opsForValue().get(captchaKey);
        // if (!registerDTO.getCaptcha().equalsIgnoreCase(cachedCaptcha)) {
        //     throw new BusinessException("验证码错误");
        // }

        // 5. 创建用户
        String encodedPassword = bCryptPasswordEncoder.encode(registerDTO.getPassword());
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("username", registerDTO.getUsername());
        userMap.put("password", encodedPassword);
        userMap.put("realName", registerDTO.getRealName());
        userMap.put("phone", registerDTO.getPhone());
        userMap.put("email", registerDTO.getEmail());
        userMap.put("role", UserRole.STUDENT.getCode());

        R<Map<String, Object>> result = userFeignClient.createUser(userMap);
        if (result == null || !result.isSuccess()) {
            String message = result != null ? result.getMessage() : "创建用户失败";
            throw new BusinessException(message);
        }

        log.info("用户注册成功, username={}", registerDTO.getUsername());
    }

    @Override
    public void logout(String token) {
        try {
            // 解析Token获取userId
            Long userId = JwtUtils.getUserId(JWT_SECRET, token);
            // 删除Redis中的Token
            String accessTokenKey = CommonConstant.REDIS_TOKEN_PREFIX + userId;
            stringRedisTemplate.delete(accessTokenKey);
            String refreshTokenKey = CommonConstant.REDIS_TOKEN_PREFIX + "refresh:" + userId;
            stringRedisTemplate.delete(refreshTokenKey);
            log.info("用户退出登录, userId={}", userId);
        } catch (Exception e) {
            log.warn("退出登录处理异常: {}", e.getMessage());
        }
    }

    @Override
    public TokenDTO refresh(String refreshToken) {
        // 1. 验证refreshToken
        if (!JwtUtils.validateToken(JWT_SECRET, refreshToken)) {
            throw new BusinessException(BusinessException.ErrorCode.TOKEN_INVALID);
        }

        // 2. 从Token中获取用户信息
        Long userId = JwtUtils.getUserId(JWT_SECRET, refreshToken);
        String username = JwtUtils.getUsername(JWT_SECRET, refreshToken);

        // 3. 检查Redis中的refreshToken是否匹配
        String refreshTokenKey = CommonConstant.REDIS_TOKEN_PREFIX + "refresh:" + userId;
        String cachedRefreshToken = stringRedisTemplate.opsForValue().get(refreshTokenKey);
        if (!refreshToken.equals(cachedRefreshToken)) {
            throw new BusinessException(BusinessException.ErrorCode.TOKEN_INVALID);
        }

        // 4. 查询用户获取最新角色信息
        R<Map<String, Object>> userResult = userFeignClient.getUserById(userId);
        if (userResult == null || !userResult.isSuccess() || userResult.getData() == null) {
            throw new BusinessException(BusinessException.ErrorCode.USER_NOT_FOUND);
        }
        String role = (String) userResult.getData().get("role");

        // 5. 生成新的Token对
        TokenDTO tokenDTO = generateTokenPair(userId, username, role);

        // 6. 更新Redis
        String accessTokenKey = CommonConstant.REDIS_TOKEN_PREFIX + userId;
        stringRedisTemplate.opsForValue().set(accessTokenKey, tokenDTO.getAccessToken(),
                ACCESS_TOKEN_EXPIRATION, TimeUnit.MILLISECONDS);
        stringRedisTemplate.opsForValue().set(refreshTokenKey, tokenDTO.getRefreshToken(),
                REFRESH_TOKEN_EXPIRATION, TimeUnit.MILLISECONDS);

        log.info("刷新Token成功, userId={}", userId);
        return tokenDTO;
    }

    @Override
    public void changePassword(Long userId, ChangePasswordDTO changePasswordDTO) {
        // 1. 校验两次密码一致
        if (!changePasswordDTO.getNewPassword().equals(changePasswordDTO.getConfirmPassword())) {
            throw new BusinessException("两次输入的新密码不一致");
        }

        // 2. 查询用户
        R<Map<String, Object>> userResult = userFeignClient.getUserById(userId);
        if (userResult == null || !userResult.isSuccess() || userResult.getData() == null) {
            throw new BusinessException(BusinessException.ErrorCode.USER_NOT_FOUND);
        }

        // 3. 验证旧密码
        String oldPassword = (String) userResult.getData().get("password");
        if (!bCryptPasswordEncoder.matches(changePasswordDTO.getOldPassword(), oldPassword)) {
            throw new BusinessException(BusinessException.ErrorCode.USER_PASSWORD_ERROR);
        }

        // 4. 更新新密码
        String encodedNewPassword = bCryptPasswordEncoder.encode(changePasswordDTO.getNewPassword());
        userFeignClient.updatePassword(userId, encodedNewPassword);

        // 5. 删除Redis中的Token，强制重新登录
        String accessTokenKey = CommonConstant.REDIS_TOKEN_PREFIX + userId;
        stringRedisTemplate.delete(accessTokenKey);
        String refreshTokenKey = CommonConstant.REDIS_TOKEN_PREFIX + "refresh:" + userId;
        stringRedisTemplate.delete(refreshTokenKey);

        log.info("用户修改密码成功, userId={}", userId);
    }

    @Override
    public UserInfoVO getCurrentUser(Long userId) {
        // 1. 查询用户基本信息
        R<Map<String, Object>> userResult = userFeignClient.getUserById(userId);
        if (userResult == null || !userResult.isSuccess() || userResult.getData() == null) {
            throw new BusinessException(BusinessException.ErrorCode.USER_NOT_FOUND);
        }

        Map<String, Object> userMap = userResult.getData();
        UserInfoVO userInfoVO = new UserInfoVO();
        userInfoVO.setId(toLong(userMap.get("id")));
        userInfoVO.setUsername((String) userMap.get("username"));
        userInfoVO.setRealName((String) userMap.get("realName"));
        userInfoVO.setPhone((String) userMap.get("phone"));
        userInfoVO.setEmail((String) userMap.get("email"));
        userInfoVO.setAvatar((String) userMap.get("avatar"));
        userInfoVO.setRole((String) userMap.get("role"));

        // 2. 查询用户角色
        try {
            R<List<Map<String, Object>>> rolesResult = userFeignClient.getUserRoles(userId);
            if (rolesResult != null && rolesResult.isSuccess() && rolesResult.getData() != null) {
                List<String> roles = rolesResult.getData().stream()
                        .map(r -> (String) r.get("name"))
                        .toList();
                userInfoVO.setRoles(roles);
            }
        } catch (Exception e) {
            log.warn("查询用户角色失败: {}", e.getMessage());
        }

        // 3. 查询用户权限
        try {
            R<List<Map<String, Object>>> permsResult = userFeignClient.getUserPermissions(userId);
            if (permsResult != null && permsResult.isSuccess() && permsResult.getData() != null) {
                List<String> permissions = permsResult.getData().stream()
                        .map(p -> (String) p.get("code"))
                        .toList();
                userInfoVO.setPermissions(permissions);
            }
        } catch (Exception e) {
            log.warn("查询用户权限失败: {}", e.getMessage());
        }

        return userInfoVO;
    }

    /**
     * 生成Token对（accessToken + refreshToken）
     */
    private TokenDTO generateTokenPair(Long userId, String username, String role) {
        // 生成AccessToken
        Map<String, Object> accessClaims = new HashMap<>();
        accessClaims.put("userId", userId);
        accessClaims.put("username", username);
        accessClaims.put("role", role);
        accessClaims.put("tokenType", "access");
        String accessToken = JwtUtils.generateToken(JWT_SECRET, ACCESS_TOKEN_EXPIRATION, accessClaims);

        // 生成RefreshToken
        Map<String, Object> refreshClaims = new HashMap<>();
        refreshClaims.put("userId", userId);
        refreshClaims.put("username", username);
        refreshClaims.put("tokenType", "refresh");
        String refreshToken = JwtUtils.generateToken(JWT_SECRET, REFRESH_TOKEN_EXPIRATION, refreshClaims);

        return new TokenDTO(accessToken, refreshToken, ACCESS_TOKEN_EXPIRATION / 1000);
    }

    /**
     * Object转Long
     */
    private Long toLong(Object obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof Number) {
            return ((Number) obj).longValue();
        }
        if (obj instanceof String) {
            return Long.parseLong((String) obj);
        }
        return null;
    }

    /**
     * Object转Integer
     */
    private Integer toInteger(Object obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof Number) {
            return ((Number) obj).intValue();
        }
        if (obj instanceof String) {
            return Integer.parseInt((String) obj);
        }
        return null;
    }
}
