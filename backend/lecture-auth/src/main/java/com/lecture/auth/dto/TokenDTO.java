package com.lecture.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Map;

/**
 * Token响应DTO
 */
@Data
public class TokenDTO {

    /**
     * 访问令牌
     */
    @NotBlank(message = "accessToken不能为空")
    private String accessToken;

    /**
     * 刷新令牌
     */
    @NotBlank(message = "refreshToken不能为空")
    private String refreshToken;

    /**
     * 令牌类型
     */
    private String tokenType = "Bearer";

    /**
     * 过期时间(秒)
     */
    private Long expiresIn;

    public TokenDTO() {
    }

    public TokenDTO(String accessToken, String refreshToken, Long expiresIn) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expiresIn = expiresIn;
    }
}
