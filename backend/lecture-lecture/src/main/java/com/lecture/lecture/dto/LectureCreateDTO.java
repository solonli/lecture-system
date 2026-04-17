package com.lecture.lecture.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 创建讲座DTO
 */
@Data
public class LectureCreateDTO {

    @NotBlank(message = "讲座标题不能为空")
    private String title;

    private String description;

    private String coverImage;

    @NotBlank(message = "讲座分类不能为空")
    private String category;

    @NotBlank(message = "讲座类型不能为空")
    private String type;

    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    private String location;

    private String onlineUrl;

    private String livePushUrl;

    private String livePullUrl;

    private Integer capacity = 200;

    private Long expertId;

    @NotNull(message = "发布人ID不能为空")
    private Long publisherId;

    private LocalDateTime enrollmentStartTime;

    private LocalDateTime enrollmentEndTime;

    private Boolean needAudit = false;

    private Boolean allowCancel = true;

    private Integer signInDuration;

    private Boolean isReplayEnabled = false;

    private String replayUrl;

    private LocalDateTime replayExpireTime;
}
