package com.lecture.common.enums;

import lombok.Getter;

/**
 * 讲座分类枚举
 */
@Getter
public enum LectureCategory {

    ACADEMIC("ACADEMIC", "学术讲座"),
    CAREER("CAREER", "职业发展"),
    MENTAL_HEALTH("MENTAL_HEALTH", "心理健康"),
    SKILL_TRAINING("SKILL_TRAINING", "技能培训"),
    OTHER("OTHER", "其他");

    private final String code;
    private final String description;

    LectureCategory(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static LectureCategory fromCode(String code) {
        for (LectureCategory category : values()) {
            if (category.getCode().equals(code)) {
                return category;
            }
        }
        throw new IllegalArgumentException("未知的讲座分类: " + code);
    }
}
