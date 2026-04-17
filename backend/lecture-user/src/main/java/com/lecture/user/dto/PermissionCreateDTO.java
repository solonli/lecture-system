package com.lecture.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建权限DTO
 */
@Data
public class PermissionCreateDTO {

    /**
     * 父权限ID
     */
    private Long parentId;

    /**
     * 权限编码
     */
    @NotBlank(message = "权限编码不能为空")
    @Size(max = 128, message = "权限编码不能超过128个字符")
    private String code;

    /**
     * 权限名称
     */
    @NotBlank(message = "权限名称不能为空")
    @Size(max = 64, message = "权限名称不能超过64个字符")
    private String name;

    /**
     * 权限类型: menu-菜单 button-按钮 api-接口
     */
    @NotBlank(message = "权限类型不能为空")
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
}
