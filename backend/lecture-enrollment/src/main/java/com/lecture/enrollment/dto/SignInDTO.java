package com.lecture.enrollment.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * 签到请求DTO
 */
@Data
public class SignInDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 签到类型: QR_CODE/GPS/MANUAL
     */
    @NotBlank(message = "签到类型不能为空")
    private String signInType;

    /**
     * 二维码Token
     */
    private String qrcodeToken;

    /**
     * IP地址
     */
    private String ip;

    /**
     * 设备信息
     */
    private String deviceInfo;
}
