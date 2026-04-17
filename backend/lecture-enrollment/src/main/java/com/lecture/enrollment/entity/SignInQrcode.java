package com.lecture.enrollment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 签到二维码实体
 */
@Data
@TableName("sign_in_qrcode")
public class SignInQrcode implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long lectureId;

    private String qrcodeToken;

    private Integer refreshInterval;

    private LocalDateTime expireTime;

    private LocalDateTime createdAt;
}
