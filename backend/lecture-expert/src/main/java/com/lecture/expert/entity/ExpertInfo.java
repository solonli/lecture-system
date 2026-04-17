package com.lecture.expert.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 专家信息实体
 */
@Data
@TableName("expert_info")
public class ExpertInfo {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 关联用户ID */
    private Long userId;

    /** 专家姓名 */
    private String name;

    /** 职称 */
    private String title;

    /** 研究领域 */
    private String researchField;

    /** 所属机构 */
    private String organization;

    /** 联系电话 */
    private String phone;

    /** 联系邮箱 */
    private String email;

    /** 头像URL */
    private String avatar;

    /** 个人简介 */
    private String bio;

    /** 状态: ACTIVE/INACTIVE */
    private String status;

    /** 预约状态: AVAILABLE/UNAVAILABLE */
    private String bookingStatus;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
