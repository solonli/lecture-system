package com.lecture.statistics.service;

import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.statistics.entity.LectureCertificate;

/**
 * 证书服务接口
 */
public interface CertificateService {

    /**
     * 生成证书
     */
    LectureCertificate generateCertificate(Long userId, Long lectureId);

    /**
     * 获取证书
     */
    LectureCertificate getCertificate(Long certificateId);

    /**
     * 获取用户证书列表
     */
    PageResult<LectureCertificate> getUserCertificates(Long userId, PageQueryDTO query);

    /**
     * 验证证书
     */
    LectureCertificate verifyCertificate(String certificateNo);
}
