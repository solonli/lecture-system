package com.lecture.common.enums;

import lombok.Getter;

/**
 * 评价状态枚举
 */
@Getter
public enum ReviewStatus {

    NORMAL("NORMAL", "正常"),
    HIDDEN("HIDDEN", "已隐藏"),
    DELETED("DELETED", "已删除");

    private final String code;
    private final String description;

    ReviewStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static ReviewStatus fromCode(String code) {
        for (ReviewStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的评价状态: " + code);
    }
}
