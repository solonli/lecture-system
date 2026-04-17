package com.lecture.statistics.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.exception.BusinessException;
import com.lecture.common.result.PageResult;
import com.lecture.statistics.entity.UserCollection;
import com.lecture.statistics.mapper.UserCollectionMapper;
import com.lecture.statistics.service.UserCollectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 用户收藏服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserCollectionServiceImpl implements UserCollectionService {

    private final UserCollectionMapper userCollectionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void collect(Long userId, Long targetId, String targetType) {
        // 检查是否已收藏
        if (isCollected(userId, targetId, targetType)) {
            log.warn("用户 {} 已收藏 {}({})", userId, targetType, targetId);
            return;
        }

        UserCollection collection = new UserCollection();
        collection.setUserId(userId);
        collection.setTargetId(targetId);
        collection.setTargetType(targetType);
        collection.setCreatedAt(LocalDateTime.now());

        userCollectionMapper.insert(collection);
        log.info("用户 {} 收藏 {}({}) 成功", userId, targetType, targetId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void uncollect(Long userId, Long targetId, String targetType) {
        LambdaQueryWrapper<UserCollection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCollection::getUserId, userId)
                .eq(UserCollection::getTargetId, targetId)
                .eq(UserCollection::getTargetType, targetType);
        userCollectionMapper.delete(wrapper);
        log.info("用户 {} 取消收藏 {}({})", userId, targetType, targetId);
    }

    @Override
    public boolean isCollected(Long userId, Long targetId, String targetType) {
        LambdaQueryWrapper<UserCollection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCollection::getUserId, userId)
                .eq(UserCollection::getTargetId, targetId)
                .eq(UserCollection::getTargetType, targetType);
        return userCollectionMapper.selectCount(wrapper) > 0;
    }

    @Override
    public PageResult<UserCollection> getUserCollections(Long userId, String targetType, PageQueryDTO query) {
        Page<UserCollection> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<UserCollection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCollection::getUserId, userId);
        if (StrUtil.isNotBlank(targetType)) {
            wrapper.eq(UserCollection::getTargetType, targetType);
        }
        wrapper.orderByDesc(UserCollection::getCreatedAt);

        Page<UserCollection> result = userCollectionMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), query.getSize(), query.getPage());
    }
}
