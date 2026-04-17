package com.lecture.lecture.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 上传资料DTO
 */
@Data
public class MaterialUploadDTO {

    @NotNull(message = "讲座ID不能为空")
    private Long lectureId;

    @NotBlank(message = "资料名称不能为空")
    private String materialName;

    @NotBlank(message = "资料类型不能为空")
    private String materialType;

    @NotBlank(message = "文件URL不能为空")
    private String fileUrl;

    private Long fileSize;

    @NotNull(message = "上传用户ID不能为空")
    private Long uploadUserId;

    private Integer sortOrder = 0;
}
