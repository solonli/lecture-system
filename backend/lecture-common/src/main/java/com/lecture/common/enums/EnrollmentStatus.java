package com.lecture.common.enums;

import lombok.Getter;

/**
 * 报名状态枚举
 */
@Getter
public enum EnrollmentStatus {

    PENDING("PENDING", "待审核"),
    APPROVED("APPROVED", "已通过"),
    REJECTED("REJECTED", "已拒绝"),
    CANCELLED("CANCELLED", "已取消"),
    WAITLIST("WAITLIST", "候补中");

    private final String code;
    private final String description;

    EnrollmentStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static EnrollmentStatus fromCode(String code) {
        for (EnrollmentStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的报名状态: " + code);
    }
}
