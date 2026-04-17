package com.lecture.statistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 讲座证书实体
 */
@Data
@TableName("lecture_certificate")
public class LectureCertificate implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;

    private Long lectureId;

    /**
     * 证书编号
     */
    private String certificateNo;

    /**
     * 证书文件URL
     */
    private String certificateUrl;

    /**
     * 颁发时间
     */
    private LocalDateTime issuedAt;

    private LocalDateTime createdAt;
}
