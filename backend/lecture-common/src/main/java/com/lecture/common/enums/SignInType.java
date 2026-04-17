package com.lecture.common.enums;

import lombok.Getter;

/**
 * 签到类型枚举
 */
@Getter
public enum SignInType {

    QR_CODE("QR_CODE", "二维码签到"),
    GPS("GPS", "GPS定位签到"),
    MANUAL("MANUAL", "手动签到");

    private final String code;
    private final String description;

    SignInType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static SignInType fromCode(String code) {
        for (SignInType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知的签到类型: " + code);
    }
}
