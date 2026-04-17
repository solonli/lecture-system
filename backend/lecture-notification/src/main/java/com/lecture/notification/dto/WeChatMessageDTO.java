package com.lecture.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * 微信模板消息DTO
 */
@Data
public class WeChatMessageDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotBlank(message = "模板编码不能为空")
    private String templateCode;

    private Map<String, String> data;
}
