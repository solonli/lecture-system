package com.lecture.notification.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.exception.BusinessException;
import com.lecture.common.result.PageResult;
import com.lecture.notification.entity.Notification;
import com.lecture.notification.mapper.NotificationMapper;
import com.lecture.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 通知服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Notification sendNotification(Long userId, String title, String content, String type, Long relatedId, String relatedType) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type != null ? type : "SYSTEM");
        notification.setIsRead(false);
        notification.setRelatedId(relatedId);
        notification.setRelatedType(relatedType);
        notification.setCreatedAt(LocalDateTime.now());

        notificationMapper.insert(notification);
        log.info("发送通知给用户 {}: {}", userId, title);
        return notification;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendBatchNotification(List<Long> userIds, String title, String content, String type, Long relatedId, String relatedType) {
        for (Long userId : userIds) {
            sendNotification(userId, title, content, type, relatedId, relatedType);
        }
        log.info("批量发送通知给 {} 个用户", userIds.size());
    }

    @Override
    public PageResult<Notification> getUserNotifications(Long userId, String type, Boolean isRead, PageQueryDTO query) {
        Page<Notification> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId);
        if (StrUtil.isNotBlank(type)) {
            wrapper.eq(Notification::getType, type);
        }
        if (isRead != null) {
            wrapper.eq(Notification::getIsRead, isRead);
        }
        wrapper.orderByDesc(Notification::getCreatedAt);

        Page<Notification> result = notificationMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), query.getSize(), query.getPage());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationMapper.selectById(notificationId);
        if (notification == null) {
            throw new BusinessException("通知不存在");
        }
        if (!notification.getUserId().equals(userId)) {
            throw new BusinessException(BusinessException.ErrorCode.FORBIDDEN);
        }

        notification.setIsRead(true);
        notificationMapper.updateById(notification);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAllAsRead(Long userId) {
        LambdaUpdateWrapper<Notification> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, false)
                .set(Notification::getIsRead, true);
        notificationMapper.update(null, wrapper);
        log.info("用户 {} 所有通知已标记为已读", userId);
    }

    @Override
    public long getUnreadCount(Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, false);
        return notificationMapper.selectCount(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteNotification(Long notificationId, Long userId) {
        Notification notification = notificationMapper.selectById(notificationId);
        if (notification == null) {
            throw new BusinessException("通知不存在");
        }
        if (!notification.getUserId().equals(userId)) {
            throw new BusinessException(BusinessException.ErrorCode.FORBIDDEN);
        }

        notificationMapper.deleteById(notificationId);
        log.info("用户 {} 删除通知 {}", userId, notificationId);
    }
}
