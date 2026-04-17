package com.lecture.lecture.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 更新讲座DTO
 */
@Data
public class LectureUpdateDTO {

    private String title;

    private String description;

    private String coverImage;

    private String category;

    private String type;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String location;

    private String onlineUrl;

    private String livePushUrl;

    private String livePullUrl;

    private Integer capacity;

    private Long expertId;

    private LocalDateTime enrollmentStartTime;

    private LocalDateTime enrollmentEndTime;

    private Boolean needAudit;

    private Boolean allowCancel;

    private Integer signInDuration;

    private Boolean isReplayEnabled;

    private String replayUrl;

    private LocalDateTime replayExpireTime;
}
