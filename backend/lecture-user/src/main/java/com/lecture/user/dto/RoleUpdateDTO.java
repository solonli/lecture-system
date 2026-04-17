package com.lecture.user.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新角色DTO
 */
@Data
public class RoleUpdateDTO {

    /**
     * 角色编码
     */
    @Size(max = 64, message = "角色编码不能超过64个字符")
    private String code;

    /**
     * 角色名称
     */
    @Size(max = 64, message = "角色名称不能超过64个字符")
    private String name;

    /**
     * 角色描述
     */
    private String description;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 状态
     */
    private Integer status;
}
