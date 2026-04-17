package com.lecture.lecture.service;

import com.lecture.lecture.entity.LectureTag;

import java.util.List;

/**
 * 讲座标签服务接口
 */
public interface LectureTagService {

    /**
     * 添加标签
     */
    LectureTag addTag(Long lectureId, String tagName);

    /**
     * 删除标签
     */
    void removeTag(Long tagId);

    /**
     * 获取讲座标签
     */
    List<LectureTag> getTagsByLectureId(Long lectureId);
}
