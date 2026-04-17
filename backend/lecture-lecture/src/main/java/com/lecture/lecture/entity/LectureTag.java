package com.lecture.lecture.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 讲座标签实体
 */
@Data
@TableName("lecture_tag")
public class LectureTag {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 讲座ID */
    private Long lectureId;

    /** 标签名称 */
    private String tagName;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
