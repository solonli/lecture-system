package com.lecture.statistics.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 证书生成DTO
 */
@Data
public class CertificateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "讲座ID不能为空")
    private Long lectureId;
}
