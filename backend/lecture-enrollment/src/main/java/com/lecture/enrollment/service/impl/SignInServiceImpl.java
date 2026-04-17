package com.lecture.enrollment.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.exception.BusinessException;
import com.lecture.common.result.PageResult;
import com.lecture.enrollment.entity.Enrollment;
import com.lecture.enrollment.entity.SignInQrcode;
import com.lecture.enrollment.entity.SignInRecord;
import com.lecture.enrollment.mapper.EnrollmentMapper;
import com.lecture.enrollment.mapper.SignInQrcodeMapper;
import com.lecture.enrollment.mapper.SignInRecordMapper;
import com.lecture.enrollment.service.SignInService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 签到服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SignInServiceImpl implements SignInService {

    private final SignInRecordMapper signInRecordMapper;
    private final SignInQrcodeMapper signInQrcodeMapper;
    private final EnrollmentMapper enrollmentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SignInQrcode generateQrcode(Long lectureId, Integer refreshInterval) {
        if (refreshInterval == null || refreshInterval <= 0) {
            refreshInterval = 60;
        }

        // 使之前的二维码失效
        LambdaQueryWrapper<SignInQrcode> expireWrapper = new LambdaQueryWrapper<>();
        expireWrapper.eq(SignInQrcode::getLectureId, lectureId)
                .gt(SignInQrcode::getExpireTime, LocalDateTime.now());
        SignInQrcode oldQrcode = signInQrcodeMapper.selectOne(expireWrapper);
        if (oldQrcode != null) {
            oldQrcode.setExpireTime(LocalDateTime.now());
            signInQrcodeMapper.updateById(oldQrcode);
        }

        // 生成新二维码
        SignInQrcode qrcode = new SignInQrcode();
        qrcode.setLectureId(lectureId);
        qrcode.setQrcodeToken(IdUtil.simpleUUID());
        qrcode.setRefreshInterval(refreshInterval);
        qrcode.setExpireTime(LocalDateTime.now().plusSeconds(refreshInterval));
        qrcode.setCreatedAt(LocalDateTime.now());

        signInQrcodeMapper.insert(qrcode);
        log.info("讲座 {} 生成签到二维码, token: {}", lectureId, qrcode.getQrcodeToken());
        return qrcode;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SignInRecord signIn(Long lectureId, Long userId, String signInType, String qrcodeToken, String ip, String deviceInfo) {
        // 检查是否已签到
        LambdaQueryWrapper<SignInRecord> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(SignInRecord::getLectureId, lectureId)
                .eq(SignInRecord::getUserId, userId);
        SignInRecord existRecord = signInRecordMapper.selectOne(existWrapper);
        if (existRecord != null) {
            throw new BusinessException("已签到，请勿重复签到");
        }

        // 检查报名状态
        LambdaQueryWrapper<Enrollment> enrollmentWrapper = new LambdaQueryWrapper<>();
        enrollmentWrapper.eq(Enrollment::getLectureId, lectureId)
                .eq(Enrollment::getUserId, userId)
                .eq(Enrollment::getStatus, "APPROVED");
        Enrollment enrollment = enrollmentMapper.selectOne(enrollmentWrapper);
        if (enrollment == null) {
            throw new BusinessException("未报名或报名未通过，无法签到");
        }

        // 如果是二维码签到，验证二维码
        if ("QR_CODE".equals(signInType)) {
            if (qrcodeToken == null || !validateQrcode(lectureId, qrcodeToken)) {
                throw new BusinessException("二维码无效或已过期");
            }
        }

        // 创建签到记录
        SignInRecord record = new SignInRecord();
        record.setLectureId(lectureId);
        record.setUserId(userId);
        record.setSignInType(signInType);
        record.setSignInTime(LocalDateTime.now());
        record.setIp(ip);
        record.setDeviceInfo(deviceInfo);
        record.setCreatedAt(LocalDateTime.now());

        signInRecordMapper.insert(record);
        log.info("用户 {} 签到讲座 {} 成功, 类型: {}", userId, lectureId, signInType);
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SignInRecord manualSignIn(Long lectureId, Long userId) {
        return signIn(lectureId, userId, "MANUAL", null, null, null);
    }

    @Override
    public PageResult<SignInRecord> getSignInRecords(Long lectureId, PageQueryDTO query) {
        Page<SignInRecord> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<SignInRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SignInRecord::getLectureId, lectureId)
                .orderByDesc(SignInRecord::getSignInTime);

        Page<SignInRecord> result = signInRecordMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), query.getSize(), query.getPage());
    }

    @Override
    public Map<String, Object> getSignInStats(Long lectureId) {
        Map<String, Object> stats = new HashMap<>();

        // 总报名人数
        LambdaQueryWrapper<Enrollment> enrollWrapper = new LambdaQueryWrapper<>();
        enrollWrapper.eq(Enrollment::getLectureId, lectureId)
                .eq(Enrollment::getStatus, "APPROVED");
        long totalEnrolled = enrollmentMapper.selectCount(enrollWrapper);
        stats.put("totalEnrolled", totalEnrolled);

        // 已签到人数
        LambdaQueryWrapper<SignInRecord> signWrapper = new LambdaQueryWrapper<>();
        signWrapper.eq(SignInRecord::getLectureId, lectureId);
        long totalSignedIn = signInRecordMapper.selectCount(signWrapper);
        stats.put("totalSignedIn", totalSignedIn);

        // 签到率
        double signInRate = totalEnrolled > 0 ? (double) totalSignedIn / totalEnrolled * 100 : 0;
        stats.put("signInRate", Math.round(signInRate * 100.0) / 100.0);

        // 各类型签到统计
        Map<String, Long> typeStats = new HashMap<>();
        for (String type : new String[]{"QR_CODE", "GPS", "MANUAL"}) {
            LambdaQueryWrapper<SignInRecord> typeWrapper = new LambdaQueryWrapper<>();
            typeWrapper.eq(SignInRecord::getLectureId, lectureId)
                    .eq(SignInRecord::getSignInType, type);
            typeStats.put(type, signInRecordMapper.selectCount(typeWrapper));
        }
        stats.put("typeStats", typeStats);

        return stats;
    }

    @Override
    public boolean validateQrcode(Long lectureId, String qrcodeToken) {
        LambdaQueryWrapper<SignInQrcode> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SignInQrcode::getLectureId, lectureId)
                .eq(SignInQrcode::getQrcodeToken, qrcodeToken)
                .gt(SignInQrcode::getExpireTime, LocalDateTime.now());
        return signInQrcodeMapper.selectCount(wrapper) > 0;
    }
}
