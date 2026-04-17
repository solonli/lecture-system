package com.lecture.notification.service;

import java.util.Map;

/**
 * 微信通知服务接口
 */
public interface WeChatNotificationService {

    /**
     * 发送微信模板消息
     */
    void sendWeChatTemplateMessage(Long userId, String templateCode, Map<String, String> data);
}
