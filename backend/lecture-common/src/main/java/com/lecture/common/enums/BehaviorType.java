package com.lecture.common.enums;

import lombok.Getter;

/**
 * 用户行为类型枚举
 */
@Getter
public enum BehaviorType {

    VIEW("VIEW", "浏览"),
    ENROLL("ENROLL", "报名"),
    SIGN_IN("SIGN_IN", "签到"),
    REVIEW("REVIEW", "评价"),
    LIKE("LIKE", "点赞"),
    COLLECT("COLLECT", "收藏"),
    SHARE("SHARE", "分享");

    private final String code;
    private final String description;

    BehaviorType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static BehaviorType fromCode(String code) {
        for (BehaviorType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知的行为类型: " + code);
    }
}
