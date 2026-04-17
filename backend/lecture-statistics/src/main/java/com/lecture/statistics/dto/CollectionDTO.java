package com.lecture.statistics.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 收藏DTO
 */
@Data
public class CollectionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "目标ID不能为空")
    private Long targetId;

    @NotBlank(message = "目标类型不能为空")
    private String targetType;
}
