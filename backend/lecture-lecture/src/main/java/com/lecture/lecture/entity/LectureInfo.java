package com.lecture.lecture.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 讲座信息实体
 */
@Data
@TableName("lecture_info")
public class LectureInfo {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 讲座标题 */
    private String title;

    /** 讲座描述 */
    private String description;

    /** 封面图片URL */
    private String coverImage;

    /** 分类: ACADEMIC/CAREER/MENTAL_HEALTH/SKILL_TRAINING/OTHER */
    private String category;

    /** 类型: ONLINE/OFFLINE/HYBRID */
    private String type;

    /** 开始时间 */
    private LocalDateTime startTime;

    /** 结束时间 */
    private LocalDateTime endTime;

    /** 线下地点 */
    private String location;

    /** 线上地址 */
    private String onlineUrl;

    /** 直播推流地址 */
    private String livePushUrl;

    /** 直播拉流地址 */
    private String livePullUrl;

    /** 容纳人数 */
    private Integer capacity;

    /** 已报名人数 */
    private Integer enrolledCount;

    /** 已签到人数 */
    private Integer signInCount;

    /** 状态: DRAFT/PUBLISHED/ENROLLING/IN_PROGRESS/ENDED/CANCELLED */
    private String status;

    /** 主讲专家ID */
    private Long expertId;

    /** 发布人ID */
    private Long publisherId;

    /** 报名开始时间 */
    private LocalDateTime enrollmentStartTime;

    /** 报名截止时间 */
    private LocalDateTime enrollmentEndTime;

    /** 是否需要审核 */
    private Boolean needAudit;

    /** 是否允许取消报名 */
    private Boolean allowCancel;

    /** 签到有效时长(分钟) */
    private Integer signInDuration;

    /** 是否开启回放 */
    private Boolean isReplayEnabled;

    /** 回放地址 */
    private String replayUrl;

    /** 回放过期时间 */
    private LocalDateTime replayExpireTime;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;
}
