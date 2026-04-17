package com.lecture.statistics.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.exception.BusinessException;
import com.lecture.common.result.PageResult;
import com.lecture.statistics.entity.LectureCertificate;
import com.lecture.statistics.mapper.LectureCertificateMapper;
import com.lecture.statistics.service.CertificateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 证书服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CertificateServiceImpl implements CertificateService {

    private final LectureCertificateMapper lectureCertificateMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LectureCertificate generateCertificate(Long userId, Long lectureId) {
        // 检查是否已存在证书
        LambdaQueryWrapper<LectureCertificate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LectureCertificate::getUserId, userId)
                .eq(LectureCertificate::getLectureId, lectureId);
        LectureCertificate existing = lectureCertificateMapper.selectOne(wrapper);
        if (existing != null) {
            return existing;
        }

        // 生成证书编号
        String certificateNo = "LEC-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + "-" + IdUtil.simpleUUID().substring(0, 8).toUpperCase();

        LectureCertificate certificate = new LectureCertificate();
        certificate.setUserId(userId);
        certificate.setLectureId(lectureId);
        certificate.setCertificateNo(certificateNo);
        certificate.setIssuedAt(LocalDateTime.now());
        certificate.setCreatedAt(LocalDateTime.now());

        lectureCertificateMapper.insert(certificate);
        log.info("为用户 {} 生成讲座 {} 证书, 编号: {}", userId, lectureId, certificateNo);
        return certificate;
    }

    @Override
    public LectureCertificate getCertificate(Long certificateId) {
        LectureCertificate certificate = lectureCertificateMapper.selectById(certificateId);
        if (certificate == null) {
            throw new BusinessException("证书不存在");
        }
        return certificate;
    }

    @Override
    public PageResult<LectureCertificate> getUserCertificates(Long userId, PageQueryDTO query) {
        Page<LectureCertificate> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<LectureCertificate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LectureCertificate::getUserId, userId)
                .orderByDesc(LectureCertificate::getCreatedAt);

        Page<LectureCertificate> result = lectureCertificateMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), query.getSize(), query.getPage());
    }

    @Override
    public LectureCertificate verifyCertificate(String certificateNo) {
        LectureCertificate certificate = lectureCertificateMapper.selectByCertificateNo(certificateNo);
        if (certificate == null) {
            throw new BusinessException("证书不存在或无效");
        }
        return certificate;
    }
}
