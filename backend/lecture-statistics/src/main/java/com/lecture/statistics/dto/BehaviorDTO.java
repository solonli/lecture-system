package com.lecture.statistics.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 行为记录DTO
 */
@Data
public class BehaviorDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 行为类型: VIEW/ENROLL/SIGN_IN/REVIEW/LIKE/COLLECT/SHARE
     */
    @NotBlank(message = "行为类型不能为空")
    private String behaviorType;

    /**
     * 目标ID
     */
    @NotNull(message = "目标ID不能为空")
    private Long targetId;

    /**
     * 目标类型: LECTURE/EXPERT/COMMENT
     */
    @NotBlank(message = "目标类型不能为空")
    private String targetType;

    /**
     * 停留时长(秒)
     */
    private Integer duration;
}
