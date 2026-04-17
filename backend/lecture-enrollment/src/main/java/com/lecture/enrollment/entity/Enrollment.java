package com.lecture.enrollment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 报名记录实体
 */
@Data
@TableName("enrollment")
public class Enrollment implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long lectureId;

    private Long userId;

    /**
     * 状态: PENDING/APPROVED/REJECTED/CANCELLED/WAITLIST
     */
    private String status;

    private String auditRemark;

    private LocalDateTime enrolledAt;

    private LocalDateTime cancelledAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
