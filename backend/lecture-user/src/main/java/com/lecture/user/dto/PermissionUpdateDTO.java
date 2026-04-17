package com.lecture.user.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新权限DTO
 */
@Data
public class PermissionUpdateDTO {

    /**
     * 父权限ID
     */
    private Long parentId;

    /**
     * 权限编码
     */
    @Size(max = 128, message = "权限编码不能超过128个字符")
    private String code;

    /**
     * 权限名称
     */
    @Size(max = 64, message = "权限名称不能超过64个字符")
    private String name;

    /**
     * 权限类型
     */
    @Size(max = 32, message = "权限类型不能超过32个字符")
    private String type;

    /**
     * 路径/URL
     */
    private String path;

    /**
     * 图标
     */
    private String icon;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 状态
     */
    private Integer status;
}
