package com.lecture.enrollment.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.exception.BusinessException;
import com.lecture.common.result.PageResult;
import com.lecture.enrollment.entity.Blacklist;
import com.lecture.enrollment.entity.Enrollment;
import com.lecture.enrollment.mapper.BlacklistMapper;
import com.lecture.enrollment.mapper.EnrollmentMapper;
import com.lecture.enrollment.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 报名服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentMapper enrollmentMapper;
    private final BlacklistMapper blacklistMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Enrollment enroll(Long lectureId, Long userId) {
        // 检查黑名单
        if (checkInBlacklist(userId)) {
            throw new BusinessException(BusinessException.ErrorCode.USER_IN_BLACKLIST);
        }

        // 检查重复报名
        LambdaQueryWrapper<Enrollment> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(Enrollment::getLectureId, lectureId)
                .eq(Enrollment::getUserId, userId)
                .notIn(Enrollment::getStatus, "CANCELLED", "REJECTED");
        Enrollment existEnrollment = enrollmentMapper.selectOne(existWrapper);
        if (existEnrollment != null) {
            throw new BusinessException(BusinessException.ErrorCode.ENROLLMENT_ALREADY_EXISTS);
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setLectureId(lectureId);
        enrollment.setUserId(userId);
        enrollment.setStatus("PENDING");
        enrollment.setCreatedAt(LocalDateTime.now());
        enrollment.setUpdatedAt(LocalDateTime.now());

        enrollmentMapper.insert(enrollment);
        log.info("用户 {} 报名讲座 {} 成功", userId, lectureId);
        return enrollment;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelEnrollment(Long lectureId, Long userId) {
        LambdaQueryWrapper<Enrollment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Enrollment::getLectureId, lectureId)
                .eq(Enrollment::getUserId, userId)
                .in(Enrollment::getStatus, "PENDING", "APPROVED", "WAITLIST");
        Enrollment enrollment = enrollmentMapper.selectOne(wrapper);
        if (enrollment == null) {
            throw new BusinessException(BusinessException.ErrorCode.ENROLLMENT_NOT_FOUND);
        }

        enrollment.setStatus("CANCELLED");
        enrollment.setCancelledAt(LocalDateTime.now());
        enrollment.setUpdatedAt(LocalDateTime.now());
        enrollmentMapper.updateById(enrollment);

        log.info("用户 {} 取消报名讲座 {}", userId, lectureId);

        // 处理候补队列
        processWaitlist(lectureId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveEnrollment(Long enrollmentId, String remark) {
        Enrollment enrollment = enrollmentMapper.selectById(enrollmentId);
        if (enrollment == null) {
            throw new BusinessException(BusinessException.ErrorCode.ENROLLMENT_NOT_FOUND);
        }
        if (!"PENDING".equals(enrollment.getStatus()) && !"WAITLIST".equals(enrollment.getStatus())) {
            throw new BusinessException("当前状态不允许审核");
        }

        enrollment.setStatus("APPROVED");
        enrollment.setAuditRemark(remark);
        enrollment.setEnrolledAt(LocalDateTime.now());
        enrollment.setUpdatedAt(LocalDateTime.now());
        enrollmentMapper.updateById(enrollment);

        log.info("报名记录 {} 审核通过", enrollmentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectEnrollment(Long enrollmentId, String remark) {
        Enrollment enrollment = enrollmentMapper.selectById(enrollmentId);
        if (enrollment == null) {
            throw new BusinessException(BusinessException.ErrorCode.ENROLLMENT_NOT_FOUND);
        }
        if (!"PENDING".equals(enrollment.getStatus()) && !"WAITLIST".equals(enrollment.getStatus())) {
            throw new BusinessException("当前状态不允许审核");
        }

        enrollment.setStatus("REJECTED");
        enrollment.setAuditRemark(remark);
        enrollment.setUpdatedAt(LocalDateTime.now());
        enrollmentMapper.updateById(enrollment);

        log.info("报名记录 {} 审核拒绝", enrollmentId);
    }

    @Override
    public PageResult<Enrollment> getEnrollmentList(Long lectureId, String status, PageQueryDTO query) {
        Page<Enrollment> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<Enrollment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Enrollment::getLectureId, lectureId);
        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(Enrollment::getStatus, status);
        }
        wrapper.orderByDesc(Enrollment::getCreatedAt);

        Page<Enrollment> result = enrollmentMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), query.getSize(), query.getPage());
    }

    @Override
    public PageResult<Enrollment> getUserEnrollments(Long userId, String status, PageQueryDTO query) {
        Page<Enrollment> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<Enrollment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Enrollment::getUserId, userId);
        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(Enrollment::getStatus, status);
        }
        wrapper.orderByDesc(Enrollment::getCreatedAt);

        Page<Enrollment> result = enrollmentMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), query.getSize(), query.getPage());
    }

    @Override
    public boolean checkInBlacklist(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<Blacklist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Blacklist::getUserId, userId)
                .le(Blacklist::getBanStartTime, now)
                .and(w -> w.isNull(Blacklist::getBanEndTime).or().ge(Blacklist::getBanEndTime, now));
        return blacklistMapper.selectCount(wrapper) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addToBlacklist(Long userId, String reason, Long createdBy) {
        addToBlacklist(userId, reason, createdBy, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addToBlacklist(Long userId, String reason, Long createdBy, LocalDateTime banEndTime) {
        // 先检查是否已存在有效的黑名单记录
        if (checkInBlacklist(userId)) {
            log.warn("用户 {} 已在黑名单中", userId);
            return;
        }

        Blacklist blacklist = new Blacklist();
        blacklist.setUserId(userId);
        blacklist.setReason(reason);
        blacklist.setBanStartTime(LocalDateTime.now());
        blacklist.setBanEndTime(banEndTime);
        blacklist.setCreatedBy(createdBy);
        blacklist.setCreatedAt(LocalDateTime.now());
        blacklistMapper.insert(blacklist);

        log.info("用户 {} 已被加入黑名单, 原因: {}", userId, reason);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeFromBlacklist(Long userId) {
        LambdaQueryWrapper<Blacklist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Blacklist::getUserId, userId);
        blacklistMapper.delete(wrapper);
        log.info("用户 {} 已从黑名单移除", userId);
    }

    @Override
    public PageResult<Blacklist> getBlacklist(PageQueryDTO query) {
        Page<Blacklist> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<Blacklist> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Blacklist::getCreatedAt);

        Page<Blacklist> result = blacklistMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), query.getSize(), query.getPage());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoCancelNoShow() {
        log.info("开始执行超期未签到自动取消报名任务...");
        // 此任务应由定时任务调用，检查已过签到截止时间但未签到的报名记录
        // 实际实现需要查询讲座的签到截止时间，这里提供框架逻辑
        log.info("超期未签到自动取消报名任务执行完成");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processWaitlist(Long lectureId) {
        log.info("开始处理讲座 {} 的候补队列...", lectureId);
        // 查找候补中的第一条记录，自动审核通过
        LambdaQueryWrapper<Enrollment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Enrollment::getLectureId, lectureId)
                .eq(Enrollment::getStatus, "WAITLIST")
                .orderByAsc(Enrollment::getCreatedAt)
                .last("LIMIT 1");
        Enrollment waitlistEnrollment = enrollmentMapper.selectOne(wrapper);
        if (waitlistEnrollment != null) {
            approveEnrollment(waitlistEnrollment.getId(), "候补自动通过");
            log.info("候补用户 {} 自动通过审核", waitlistEnrollment.getUserId());
        }
        log.info("讲座 {} 候补队列处理完成", lectureId);
    }
}
