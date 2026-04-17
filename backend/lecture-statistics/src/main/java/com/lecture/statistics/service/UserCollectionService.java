package com.lecture.statistics.service;

import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.statistics.entity.UserCollection;

/**
 * 用户收藏服务接口
 */
public interface UserCollectionService {

    /**
     * 收藏
     */
    void collect(Long userId, Long targetId, String targetType);

    /**
     * 取消收藏
     */
    void uncollect(Long userId, Long targetId, String targetType);

    /**
     * 是否已收藏
     */
    boolean isCollected(Long userId, Long targetId, String targetType);

    /**
     * 获取用户收藏列表
     */
    PageResult<UserCollection> getUserCollections(Long userId, String targetType, PageQueryDTO query);
}
