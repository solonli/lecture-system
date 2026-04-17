package com.lecture.statistics.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.statistics.entity.UserBehavior;
import com.lecture.statistics.mapper.UserBehaviorMapper;
import com.lecture.statistics.service.UserBehaviorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 用户行为服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserBehaviorServiceImpl implements UserBehaviorService {

    private final UserBehaviorMapper userBehaviorMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordBehavior(Long userId, String behaviorType, Long targetId, String targetType, Integer duration) {
        UserBehavior behavior = new UserBehavior();
        behavior.setUserId(userId);
        behavior.setBehaviorType(behaviorType);
        behavior.setTargetId(targetId);
        behavior.setTargetType(targetType);
        behavior.setDuration(duration);
        behavior.setCreatedAt(LocalDateTime.now());

        userBehaviorMapper.insert(behavior);
        log.info("记录用户 {} 行为: {} -> {}({})", userId, behaviorType, targetType, targetId);
    }

    @Override
    public PageResult<UserBehavior> getUserBehaviorHistory(Long userId, String behaviorType, PageQueryDTO query) {
        Page<UserBehavior> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<UserBehavior> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserBehavior::getUserId, userId);
        if (StrUtil.isNotBlank(behaviorType)) {
            wrapper.eq(UserBehavior::getBehaviorType, behaviorType);
        }
        wrapper.orderByDesc(UserBehavior::getCreatedAt);

        Page<UserBehavior> result = userBehaviorMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), query.getSize(), query.getPage());
    }

    @Override
    public PageResult<UserBehavior> getUserBrowseHistory(Long userId, PageQueryDTO query) {
        return getUserBehaviorHistory(userId, "VIEW", query);
    }

    @Override
    public Map<String, Object> getUserLearningProfile(Long userId) {
        return userBehaviorMapper.getUserLearningProfile(userId);
    }
}
