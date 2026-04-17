package com.lecture.enrollment.controller;

import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.common.result.R;
import com.lecture.enrollment.dto.AuditDTO;
import com.lecture.enrollment.entity.Enrollment;
import com.lecture.enrollment.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 报名管理控制器
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    /**
     * 报名讲座
     */
    @PostMapping("/lectures/{lectureId}/enroll")
    public R<Enrollment> enroll(@PathVariable Long lectureId,
                                @RequestHeader("X-User-Id") Long userId) {
        return R.ok(enrollmentService.enroll(lectureId, userId));
    }

    /**
     * 取消报名
     */
    @DeleteMapping("/lectures/{lectureId}/enroll")
    public R<Void> cancelEnrollment(@PathVariable Long lectureId,
                                    @RequestHeader("X-User-Id") Long userId) {
        enrollmentService.cancelEnrollment(lectureId, userId);
        return R.ok();
    }

    /**
     * 获取报名名单
     */
    @GetMapping("/lectures/{lectureId}/enrollments")
    public R<PageResult<Enrollment>> getEnrollmentList(@PathVariable Long lectureId,
                                                        @RequestParam(required = false) String status,
                                                        @Valid PageQueryDTO query) {
        return R.ok(enrollmentService.getEnrollmentList(lectureId, status, query));
    }

    /**
     * 审核通过
     */
    @PutMapping("/enrollments/{id}/approve")
    public R<Void> approveEnrollment(@PathVariable Long id,
                                     @RequestBody(required = false) AuditDTO dto) {
        String remark = dto != null ? dto.getRemark() : null;
        enrollmentService.approveEnrollment(id, remark);
        return R.ok();
    }

    /**
     * 审核拒绝
     */
    @PutMapping("/enrollments/{id}/reject")
    public R<Void> rejectEnrollment(@PathVariable Long id,
                                    @RequestBody(required = false) AuditDTO dto) {
        String remark = dto != null ? dto.getRemark() : null;
        enrollmentService.rejectEnrollment(id, remark);
        return R.ok();
    }

    /**
     * 获取用户报名列表
     */
    @GetMapping("/users/{userId}/enrollments")
    public R<PageResult<Enrollment>> getUserEnrollments(@PathVariable Long userId,
                                                        @RequestParam(required = false) String status,
                                                        @Valid PageQueryDTO query) {
        return R.ok(enrollmentService.getUserEnrollments(userId, status, query));
    }
}
