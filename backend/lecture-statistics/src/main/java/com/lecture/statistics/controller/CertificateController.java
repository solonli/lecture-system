package com.lecture.statistics.controller;

import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.common.result.R;
import com.lecture.statistics.dto.CertificateDTO;
import com.lecture.statistics.entity.LectureCertificate;
import com.lecture.statistics.service.CertificateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 证书管理控制器
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CertificateController {

    private final CertificateService certificateService;

    /**
     * 生成证书
     */
    @PostMapping("/certificates")
    public R<LectureCertificate> generateCertificate(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody @Valid CertificateDTO dto) {
        return R.ok(certificateService.generateCertificate(userId, dto.getLectureId()));
    }

    /**
     * 获取证书
     */
    @GetMapping("/certificates/{id}")
    public R<LectureCertificate> getCertificate(@PathVariable Long id) {
        return R.ok(certificateService.getCertificate(id));
    }

    /**
     * 获取用户证书列表
     */
    @GetMapping("/users/{userId}/certificates")
    public R<PageResult<LectureCertificate>> getUserCertificates(
            @PathVariable Long userId,
            @Valid PageQueryDTO query) {
        return R.ok(certificateService.getUserCertificates(userId, query));
    }

    /**
     * 验证证书
     */
    @GetMapping("/certificates/verify/{certificateNo}")
    public R<LectureCertificate> verifyCertificate(@PathVariable String certificateNo) {
        return R.ok(certificateService.verifyCertificate(certificateNo));
    }
}
