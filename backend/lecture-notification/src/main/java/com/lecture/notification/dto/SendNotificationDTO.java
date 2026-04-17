package com.lecture.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 发送通知DTO
 */
@Data
public class SendNotificationDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 接收用户ID列表
     */
    @NotNull(message = "接收用户不能为空")
    private List<Long> userIds;

    /**
     * 通知标题
     */
    @NotBlank(message = "通知标题不能为空")
    private String title;

    /**
     * 通知内容
     */
    private String content;

    /**
     * 类型: SYSTEM/LECTURE/ENROLLMENT/SIGN_IN/REPLY
     */
    private String type;

    /**
     * 关联ID
     */
    private Long relatedId;

    /**
     * 关联类型
     */
    private String relatedType;
}
