package com.lecture.common.enums;

import lombok.Getter;

/**
 * 讲座类型枚举
 */
@Getter
public enum LectureType {

    ONLINE("ONLINE", "线上"),
    OFFLINE("OFFLINE", "线下"),
    HYBRID("HYBRID", "混合");

    private final String code;
    private final String description;

    LectureType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static LectureType fromCode(String code) {
        for (LectureType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知的讲座类型: " + code);
    }
}
