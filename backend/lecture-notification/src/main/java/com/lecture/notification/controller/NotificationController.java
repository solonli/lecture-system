package com.lecture.notification.controller;

import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.common.result.R;
import com.lecture.notification.entity.Notification;
import com.lecture.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 通知管理控制器
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * 获取通知列表
     */
    @GetMapping("/notifications")
    public R<PageResult<Notification>> getUserNotifications(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Boolean isRead,
            @Valid PageQueryDTO query) {
        return R.ok(notificationService.getUserNotifications(userId, type, isRead, query));
    }

    /**
     * 获取未读数量
     */
    @GetMapping("/notifications/unread-count")
    public R<Long> getUnreadCount(@RequestHeader("X-User-Id") Long userId) {
        return R.ok(notificationService.getUnreadCount(userId));
    }

    /**
     * 标记已读
     */
    @PutMapping("/notifications/{id}/read")
    public R<Void> markAsRead(@PathVariable Long id,
                               @RequestHeader("X-User-Id") Long userId) {
        notificationService.markAsRead(id, userId);
        return R.ok();
    }

    /**
     * 全部标记已读
     */
    @PutMapping("/notifications/read-all")
    public R<Void> markAllAsRead(@RequestHeader("X-User-Id") Long userId) {
        notificationService.markAllAsRead(userId);
        return R.ok();
    }

    /**
     * 删除通知
     */
    @DeleteMapping("/notifications/{id}")
    public R<Void> deleteNotification(@PathVariable Long id,
                                       @RequestHeader("X-User-Id") Long userId) {
        notificationService.deleteNotification(id, userId);
        return R.ok();
    }
}
