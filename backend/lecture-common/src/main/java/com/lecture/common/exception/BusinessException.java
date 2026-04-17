package com.lecture.common.exception;

import lombok.Getter;

/**
 * 业务异常
 */
@Getter
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * 错误码
     */
    private final int code;

    /**
     * 错误消息
     */
    private final String message;

    public BusinessException(String message) {
        super(message);
        this.code = 500;
        this.message = message;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
        this.message = errorCode.getMessage();
    }

    public BusinessException(ErrorCode errorCode, String detail) {
        super(errorCode.getMessage() + ": " + detail);
        this.code = errorCode.getCode();
        this.message = errorCode.getMessage() + ": " + detail;
    }

    /**
     * 错误码枚举
     */
    @Getter
    public enum ErrorCode {
        // 通用错误 1xxxx
        SUCCESS(200, "操作成功"),
        FAIL(500, "操作失败"),
        BAD_REQUEST(400, "请求参数错误"),
        UNAUTHORIZED(401, "未授权，请先登录"),
        FORBIDDEN(403, "没有访问权限"),
        NOT_FOUND(404, "资源不存在"),
        TOO_MANY_REQUESTS(429, "请求过于频繁"),

        // 用户相关 10xxx
        USER_NOT_FOUND(10001, "用户不存在"),
        USER_PASSWORD_ERROR(10002, "密码错误"),
        USER_ALREADY_EXISTS(10003, "用户名已存在"),
        USER_PHONE_EXISTS(10004, "手机号已注册"),
        USER_EMAIL_EXISTS(10005, "邮箱已注册"),
        USER_DISABLED(10006, "账号已被禁用"),
        USER_DELETED(10007, "账号已被删除"),
        TOKEN_EXPIRED(10008, "Token已过期"),
        TOKEN_INVALID(10009, "Token无效"),

        // 讲座相关 20xxx
        LECTURE_NOT_FOUND(20001, "讲座不存在"),
        LECTURE_ALREADY_STARTED(20002, "讲座已开始，无法修改"),
        LECTURE_ALREADY_ENDED(20003, "讲座已结束"),
        LECTURE_CANCELLED(20004, "讲座已取消"),
        LECTURE_ENROLLMENT_FULL(20005, "报名人数已满"),
        LECTURE_ENROLLMENT_NOT_STARTED(20006, "报名尚未开始"),
        LECTURE_ENROLLMENT_ENDED(20007, "报名已截止"),

        // 报名相关 30xxx
        ENROLLMENT_NOT_FOUND(30001, "报名记录不存在"),
        ENROLLMENT_ALREADY_EXISTS(30002, "已报名该讲座"),
        ENROLLMENT_ALREADY_CANCELLED(30003, "报名已取消"),
        ENROLLMENT_AUDIT_REJECTED(30004, "报名审核未通过"),
        USER_IN_BLACKLIST(30005, "用户已被加入黑名单"),

        // 专家相关 40xxx
        EXPERT_NOT_FOUND(40001, "专家不存在"),
        EXPERT_UNAVAILABLE(40002, "专家当前不可预约"),

        // 评价相关 50xxx
        REVIEW_NOT_FOUND(50001, "评价不存在"),
        REVIEW_ALREADY_EXISTS(50002, "已评价该讲座"),

        // 文件相关 60xxx
        FILE_UPLOAD_FAILED(60001, "文件上传失败"),
        FILE_NOT_FOUND(60002, "文件不存在"),
        FILE_TYPE_NOT_ALLOWED(60003, "文件类型不允许"),
        FILE_SIZE_EXCEEDED(60004, "文件大小超限");

        private final int code;
        private final String message;

        ErrorCode(int code, String message) {
            this.code = code;
            this.message = message;
        }
    }
}
