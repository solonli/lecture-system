package com.lecture.user.dto;

import lombok.Data;

/**
 * 用户查询DTO
 */
@Data
public class UserQueryDTO {

    /**
     * 关键词搜索（用户名/真实姓名/手机号）
     */
    private String keyword;

    /**
     * 角色筛选
     */
    private String role;

    /**
     * 状态筛选
     */
    private Integer status;
}
