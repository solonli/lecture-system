package com.lecture.statistics.service;

import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.statistics.entity.UserBehavior;

import java.util.Map;

/**
 * 用户行为服务接口
 */
public interface UserBehaviorService {

    /**
     * 记录行为
     */
    void recordBehavior(Long userId, String behaviorType, Long targetId, String targetType, Integer duration);

    /**
     * 获取用户行为历史
     */
    PageResult<UserBehavior> getUserBehaviorHistory(Long userId, String behaviorType, PageQueryDTO query);

    /**
     * 获取浏览历史
     */
    PageResult<UserBehavior> getUserBrowseHistory(Long userId, PageQueryDTO query);

    /**
     * 获取用户学习档案
     */
    Map<String, Object> getUserLearningProfile(Long userId);
}
