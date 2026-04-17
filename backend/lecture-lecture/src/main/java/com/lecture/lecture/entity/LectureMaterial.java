package com.lecture.lecture.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 讲座资料实体
 */
@Data
@TableName("lecture_material")
public class LectureMaterial {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 讲座ID */
    private Long lectureId;

    /** 资料名称 */
    private String materialName;

    /** 资料类型: VIDEO/AUDIO/DOCUMENT/IMAGE/OTHER */
    private String materialType;

    /** 文件URL */
    private String fileUrl;

    /** 文件大小(字节) */
    private Long fileSize;

    /** 上传用户ID */
    private Long uploadUserId;

    /** 排序 */
    private Integer sortOrder;

    /** 下载次数 */
    private Integer downloadCount;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
