package com.lecture.notification.service;

import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.notification.entity.Notification;

import java.util.List;

/**
 * 通知服务接口
 */
public interface NotificationService {

    /**
     * 发送通知
     */
    Notification sendNotification(Long userId, String title, String content, String type, Long relatedId, String relatedType);

    /**
     * 批量发送通知
     */
    void sendBatchNotification(List<Long> userIds, String title, String content, String type, Long relatedId, String relatedType);

    /**
     * 获取用户通知列表
     */
    PageResult<Notification> getUserNotifications(Long userId, String type, Boolean isRead, PageQueryDTO query);

    /**
     * 标记已读
     */
    void markAsRead(Long notificationId, Long userId);

    /**
     * 全部标记已读
     */
    void markAllAsRead(Long userId);

    /**
     * 获取未读数量
     */
    long getUnreadCount(Long userId);

    /**
     * 删除通知
     */
    void deleteNotification(Long notificationId, Long userId);
}
