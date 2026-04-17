package com.lecture.enrollment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 签到记录实体
 */
@Data
@TableName("sign_in_record")
public class SignInRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long lectureId;

    private Long userId;

    /**
     * 签到类型: QR_CODE/GPS/MANUAL
     */
    private String signInType;

    private LocalDateTime signInTime;

    private String ip;

    private String deviceInfo;

    private BigDecimal locationLat;

    private BigDecimal locationLng;

    private Long qrcodeId;

    private LocalDateTime createdAt;
}
