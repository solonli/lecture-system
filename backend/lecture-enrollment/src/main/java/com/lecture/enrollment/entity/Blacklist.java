package com.lecture.enrollment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 黑名单实体
 */
@Data
@TableName("blacklist")
public class Blacklist implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;

    private String reason;

    private LocalDateTime banStartTime;

    private LocalDateTime banEndTime;

    private Long createdBy;

    private LocalDateTime createdAt;
}
