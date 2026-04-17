package com.lecture.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 刷新Token请求DTO
 */
@Data
public class RefreshTokenDTO {

    /**
     * 刷新令牌
     */
    @NotBlank(message = "refreshToken不能为空")
    private String refreshToken;
}
