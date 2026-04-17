package com.lecture.statistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 讲座统计实体
 */
@Data
@TableName("lecture_statistics")
public class LectureStatistics implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long lectureId;

    /**
     * 浏览量
     */
    private Integer viewCount;

    /**
     * 报名数
     */
    private Integer enrollCount;

    /**
     * 签到数
     */
    private Integer signInCount;

    /**
     * 完播数
     */
    private Integer completeCount;

    /**
     * 平均评分
     */
    private BigDecimal avgRating;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
