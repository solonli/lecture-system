package com.lecture.expert.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 专家标签实体
 */
@Data
@TableName("expert_tag")
public class ExpertTag {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 专家ID */
    private Long expertId;

    /** 标签名称 */
    private String tagName;

    /** 标签类型: AUTO/MANUAL */
    private String tagType;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
