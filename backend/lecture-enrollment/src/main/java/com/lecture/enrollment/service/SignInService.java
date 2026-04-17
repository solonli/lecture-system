package com.lecture.enrollment.service;

import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.enrollment.entity.SignInQrcode;
import com.lecture.enrollment.entity.SignInRecord;

import java.util.Map;

/**
 * 签到服务接口
 */
public interface SignInService {

    /**
     * 生成签到二维码
     */
    SignInQrcode generateQrcode(Long lectureId, Integer refreshInterval);

    /**
     * 签到
     */
    SignInRecord signIn(Long lectureId, Long userId, String signInType, String qrcodeToken, String ip, String deviceInfo);

    /**
     * 手动签到
     */
    SignInRecord manualSignIn(Long lectureId, Long userId);

    /**
     * 获取签到记录
     */
    PageResult<SignInRecord> getSignInRecords(Long lectureId, PageQueryDTO query);

    /**
     * 获取签到统计
     */
    Map<String, Object> getSignInStats(Long lectureId);

    /**
     * 验证二维码有效性
     */
    boolean validateQrcode(Long lectureId, String qrcodeToken);
}
