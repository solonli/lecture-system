package com.lecture.auth.dto;

import lombok.Data;

import java.util.List;

/**
 * 用户信息VO（返回给前端的用户信息）
 */
@Data
public class UserInfoVO {

    /**
     * 用户ID
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 角色
     */
    private String role;

    /**
     * 角色列表
     */
    private List<String> roles;

    /**
     * 权限编码列表
     */
    private List<String> permissions;
}
