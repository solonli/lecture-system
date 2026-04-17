package com.lecture.common.enums;

import lombok.Getter;

/**
 * 通知类型枚举
 */
@Getter
public enum NotificationType {

    SYSTEM("SYSTEM", "系统通知"),
    LECTURE("LECTURE", "讲座通知"),
    ENROLLMENT("ENROLLMENT", "报名通知"),
    SIGN_IN("SIGN_IN", "签到通知"),
    REPLY("REPLY", "回复通知");

    private final String code;
    private final String description;

    NotificationType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static NotificationType fromCode(String code) {
        for (NotificationType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知的通知类型: " + code);
    }
}
