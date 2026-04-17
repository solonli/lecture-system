package com.lecture.enrollment.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 二维码生成DTO
 */
@Data
public class QrcodeDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 刷新间隔(秒)
     */
    private Integer refreshInterval = 60;
}
