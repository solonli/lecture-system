package com.lecture.lecture.service;

import com.lecture.lecture.entity.LectureMaterial;

import java.util.List;

/**
 * 讲座资料服务接口
 */
public interface LectureMaterialService {

    /**
     * 上传资料
     */
    LectureMaterial uploadMaterial(LectureMaterial material);

    /**
     * 删除资料
     */
    void deleteMaterial(Long id);

    /**
     * 获取讲座资料列表
     */
    List<LectureMaterial> getMaterialsByLectureId(Long lectureId);

    /**
     * 增加下载次数
     */
    void incrementDownloadCount(Long materialId);
}
