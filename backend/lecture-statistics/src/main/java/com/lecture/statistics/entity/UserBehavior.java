package com.lecture.statistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户行为记录实体
 */
@Data
@TableName("user_behavior")
public class UserBehavior implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;

    /**
     * 行为类型: VIEW/ENROLL/SIGN_IN/REVIEW/LIKE/COLLECT/SHARE
     */
    private String behaviorType;

    private Long targetId;

    /**
     * 目标类型: LECTURE/EXPERT/COMMENT
     */
    private String targetType;

    /**
     * 停留时长(秒)
     */
    private Integer duration;

    private LocalDateTime createdAt;
}
