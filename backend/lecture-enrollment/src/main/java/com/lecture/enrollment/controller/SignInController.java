package com.lecture.enrollment.controller;

import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.common.result.R;
import com.lecture.enrollment.dto.QrcodeDTO;
import com.lecture.enrollment.dto.SignInDTO;
import com.lecture.enrollment.entity.SignInQrcode;
import com.lecture.enrollment.entity.SignInRecord;
import com.lecture.enrollment.service.SignInService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 签到管理控制器
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class SignInController {

    private final SignInService signInService;

    /**
     * 生成签到二维码
     */
    @PostMapping("/lectures/{lectureId}/sign-qrcode")
    public R<SignInQrcode> generateQrcode(@PathVariable Long lectureId,
                                          @RequestBody(required = false) QrcodeDTO dto) {
        Integer interval = dto != null ? dto.getRefreshInterval() : null;
        return R.ok(signInService.generateQrcode(lectureId, interval));
    }

    /**
     * 签到
     */
    @PostMapping("/lectures/{lectureId}/sign")
    public R<SignInRecord> signIn(@PathVariable Long lectureId,
                                  @RequestHeader("X-User-Id") Long userId,
                                  @RequestBody @Valid SignInDTO dto) {
        return R.ok(signInService.signIn(lectureId, userId, dto.getSignInType(),
                dto.getQrcodeToken(), dto.getIp(), dto.getDeviceInfo()));
    }

    /**
     * 手动签到
     */
    @PostMapping("/lectures/{lectureId}/manual-sign")
    public R<SignInRecord> manualSignIn(@PathVariable Long lectureId,
                                        @RequestParam Long userId) {
        return R.ok(signInService.manualSignIn(lectureId, userId));
    }

    /**
     * 获取签到记录
     */
    @GetMapping("/lectures/{lectureId}/signs")
    public R<PageResult<SignInRecord>> getSignInRecords(@PathVariable Long lectureId,
                                                        @Valid PageQueryDTO query) {
        return R.ok(signInService.getSignInRecords(lectureId, query));
    }

    /**
     * 获取签到统计
     */
    @GetMapping("/lectures/{lectureId}/sign-stats")
    public R<Map<String, Object>> getSignInStats(@PathVariable Long lectureId) {
        return R.ok(signInService.getSignInStats(lectureId));
    }
}
