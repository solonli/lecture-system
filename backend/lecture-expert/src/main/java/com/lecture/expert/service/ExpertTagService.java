package com.lecture.expert.service;

import com.lecture.expert.entity.ExpertTag;

import java.util.List;

/**
 * 专家标签服务接口
 */
public interface ExpertTagService {

    /**
     * 自动生成标签（基于研究领域）
     */
    List<ExpertTag> autoGenerateTags(Long expertId);

    /**
     * 手动添加标签
     */
    ExpertTag addTag(Long expertId, String tagName);

    /**
     * 删除标签
     */
    void removeTag(Long tagId);

    /**
     * 更新标签
     */
    ExpertTag updateTag(Long tagId, String tagName);

    /**
     * 获取专家标签
     */
    List<ExpertTag> getTagsByExpertId(Long expertId);
}
