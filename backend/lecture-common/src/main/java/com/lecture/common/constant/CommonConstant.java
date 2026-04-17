package com.lecture.common.constant;

/**
 * 公共常量
 */
public final class CommonConstant {

    private CommonConstant() {
    }

    // ==================== 通用状态 ====================

    /**
     * 启用状态
     */
    public static final int STATUS_ENABLED = 1;

    /**
     * 禁用状态
     */
    public static final int STATUS_DISABLED = 0;

    /**
     * 删除标记 - 已删除
     */
    public static final int DELETED = 1;

    /**
     * 删除标记 - 未删除
     */
    public static final int NOT_DELETED = 0;

    /**
     * 是
     */
    public static final int YES = 1;

    /**
     * 否
     */
    public static final int NO = 0;

    // ==================== 默认值 ====================

    /**
     * 默认分页大小
     */
    public static final int DEFAULT_PAGE_SIZE = 10;

    /**
     * 最大分页大小
     */
    public static final int MAX_PAGE_SIZE = 100;

    /**
     * 默认密码
     */
    public static final String DEFAULT_PASSWORD = "123456";

    // ==================== Redis Key 前缀 ====================

    /**
     * 用户Token缓存前缀
     */
    public static final String REDIS_TOKEN_PREFIX = "lecture:token:";

    /**
     * 用户信息缓存前缀
     */
    public static final String REDIS_USER_PREFIX = "lecture:user:";

    /**
     * 验证码缓存前缀
     */
    public static final String REDIS_CAPTCHA_PREFIX = "lecture:captcha:";

    /**
     * 签到二维码缓存前缀
     */
    public static final String REDIS_QRCODE_PREFIX = "lecture:qrcode:";

    /**
     * 讲座报名计数缓存前缀
     */
    public static final String REDIS_ENROLLMENT_COUNT_PREFIX = "lecture:enroll:count:";

    /**
     * 分布式锁前缀
     */
    public static final String REDIS_LOCK_PREFIX = "lecture:lock:";

    /**
     * 黑名单缓存前缀
     */
    public static final String REDIS_BLACKLIST_PREFIX = "lecture:blacklist:";

    // ==================== HTTP Header ====================

    /**
     * 请求头 - 用户ID
     */
    public static final String HEADER_USER_ID = "X-User-Id";

    /**
     * 请求头 - 用户名
     */
    public static final String HEADER_USERNAME = "X-Username";

    /**
     * 请求头 - 用户角色
     */
    public static final String HEADER_USER_ROLE = "X-User-Role";

    // ==================== 文件相关 ====================

    /**
     * 头像最大大小 (2MB)
     */
    public static final long AVATAR_MAX_SIZE = 2 * 1024 * 1024L;

    /**
     * 附件最大大小 (50MB)
     */
    public static final long ATTACHMENT_MAX_SIZE = 50 * 1024 * 1024L;

    /**
     * 允许的图片类型
     */
    public static final String[] ALLOWED_IMAGE_TYPES = {"image/jpeg", "image/png", "image/gif", "image/webp"};

    /**
     * 允许的文档类型
     */
    public static final String[] ALLOWED_DOCUMENT_TYPES = {
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "application/vnd.ms-powerpoint",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation"
    };

    // ==================== MQ相关 ====================

    /**
     * 讲座交换机
     */
    public static final String LECTURE_EXCHANGE = "lecture.exchange";

    /**
     * 报名队列
     */
    public static final String ENROLLMENT_QUEUE = "lecture.enrollment.queue";

    /**
     * 签到队列
     */
    public static final String SIGN_IN_QUEUE = "lecture.signin.queue";

    /**
     * 通知队列
     */
    public static final String NOTIFICATION_QUEUE = "lecture.notification.queue";

    /**
     * 统计队列
     */
    public static final String STATISTICS_QUEUE = "lecture.statistics.queue";
}
