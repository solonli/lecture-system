package com.lecture.common.enums;

import lombok.Getter;

/**
 * 讲座状态枚举
 */
@Getter
public enum LectureStatus {

    DRAFT("DRAFT", "草稿"),
    PUBLISHED("PUBLISHED", "已发布"),
    ENROLLING("ENROLLING", "报名中"),
    IN_PROGRESS("IN_PROGRESS", "进行中"),
    ENDED("ENDED", "已结束"),
    CANCELLED("CANCELLED", "已取消");

    private final String code;
    private final String description;

    LectureStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static LectureStatus fromCode(String code) {
        for (LectureStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的讲座状态: " + code);
    }
}
