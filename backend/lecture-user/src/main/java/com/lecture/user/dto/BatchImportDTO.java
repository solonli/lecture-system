package com.lecture.user.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 批量导入用户DTO
 */
@Data
public class BatchImportDTO {

    /**
     * 用户列表
     */
    @NotEmpty(message = "导入用户列表不能为空")
    private List<UserCreateDTO> users;
}
