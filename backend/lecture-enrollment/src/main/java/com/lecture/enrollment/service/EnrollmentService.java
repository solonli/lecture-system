package com.lecture.enrollment.service;

import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.enrollment.entity.Enrollment;

/**
 * 报名服务接口
 */
public interface EnrollmentService {

    /**
     * 报名讲座
     */
    Enrollment enroll(Long lectureId, Long userId);

    /**
     * 取消报名
     */
    void cancelEnrollment(Long lectureId, Long userId);

    /**
     * 审核通过
     */
    void approveEnrollment(Long enrollmentId, String remark);

    /**
     * 审核拒绝
     */
    void rejectEnrollment(Long enrollmentId, String remark);

    /**
     * 获取报名名单
     */
    PageResult<Enrollment> getEnrollmentList(Long lectureId, String status, PageQueryDTO query);

    /**
     * 获取用户报名列表
     */
    PageResult<Enrollment> getUserEnrollments(Long userId, String status, PageQueryDTO query);

    /**
     * 检查是否在黑名单
     */
    boolean checkInBlacklist(Long userId);

    /**
     * 添加黑名单
     */
    void addToBlacklist(Long userId, String reason, Long createdBy);

    /**
     * 添加黑名单(带结束时间)
     */
    void addToBlacklist(Long userId, String reason, Long createdBy, java.time.LocalDateTime banEndTime);

    /**
     * 移除黑名单
     */
    void removeFromBlacklist(Long userId);

    /**
     * 获取黑名单列表
     */
    PageResult<com.lecture.enrollment.entity.Blacklist> getBlacklist(PageQueryDTO query);

    /**
     * 定时任务：超期未签到自动取消报名
     */
    void autoCancelNoShow();

    /**
     * 处理候补队列
     */
    void processWaitlist(Long lectureId);
}
