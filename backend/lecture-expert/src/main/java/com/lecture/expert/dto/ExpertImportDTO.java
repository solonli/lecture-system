package com.lecture.expert.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 批量导入专家DTO
 */
@Data
public class ExpertImportDTO {

    @NotNull(message = "关联用户ID不能为空")
    private Long userId;

    @NotBlank(message = "专家姓名不能为空")
    private String name;

    private String title;

    private String researchField;

    private String organization;

    private String phone;

    private String email;

    private String avatar;

    private String bio;
}
