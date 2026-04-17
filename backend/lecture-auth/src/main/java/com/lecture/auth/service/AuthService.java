package com.lecture.auth.service;

import com.lecture.auth.dto.ChangePasswordDTO;
import com.lecture.auth.dto.TokenDTO;
import com.lecture.auth.dto.UserInfoVO;
import com.lecture.common.dto.LoginDTO;
import com.lecture.common.dto.RegisterDTO;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 登录
     */
    TokenDTO login(LoginDTO loginDTO, String ip);

    /**
     * 注册
     */
    void register(RegisterDTO registerDTO);

    /**
     * 退出登录
     */
    void logout(String token);

    /**
     * 刷新Token
     */
    TokenDTO refresh(String refreshToken);

    /**
     * 修改密码
     */
    void changePassword(Long userId, ChangePasswordDTO changePasswordDTO);

    /**
     * 获取当前登录用户信息
     */
    UserInfoVO getCurrentUser(Long userId);
}
