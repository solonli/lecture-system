package com.lecture.notification.service.impl;

import com.lecture.notification.entity.NotificationTemplate;
import com.lecture.notification.mapper.NotificationTemplateMapper;
import com.lecture.notification.service.WeChatNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 微信通知服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WeChatNotificationServiceImpl implements WeChatNotificationService {

    private final NotificationTemplateMapper notificationTemplateMapper;

    @Override
    public void sendWeChatTemplateMessage(Long userId, String templateCode, Map<String, String> data) {
        // 查找模板
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<NotificationTemplate> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(NotificationTemplate::getTemplateCode, templateCode)
                .eq(NotificationTemplate::getChannel, "WECHAT");
        NotificationTemplate template = notificationTemplateMapper.selectOne(wrapper);

        if (template == null) {
            log.warn("微信模板不存在: {}", templateCode);
            return;
        }

        // 替换模板变量
        String title = template.getTitleTemplate();
        String content = template.getContentTemplate();
        if (data != null) {
            for (Map.Entry<String, String> entry : data.entrySet()) {
                String placeholder = "{" + entry.getKey() + "}";
                title = title.replace(placeholder, entry.getValue());
                content = content.replace(placeholder, entry.getValue());
            }
        }

        // TODO: 调用微信API发送模板消息
        // 当前为框架实现，实际需要集成微信SDK
        log.info("发送微信模板消息给用户 {}: title={}, content={}", userId, title, content);
    }
}
