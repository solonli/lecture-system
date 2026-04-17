package com.lecture.notification.service;

import com.lecture.notification.entity.NotificationTemplate;

import java.util.List;

/**
 * 通知模板服务接口
 */
public interface NotificationTemplateService {

    /**
     * 创建模板
     */
    NotificationTemplate createTemplate(NotificationTemplate template);

    /**
     * 更新模板
     */
    void updateTemplate(NotificationTemplate template);

    /**
     * 根据编码获取模板
     */
    NotificationTemplate getTemplateByCode(String code);

    /**
     * 获取所有模板
     */
    List<NotificationTemplate> getAllTemplates();

    /**
     * 删除模板
     */
    void deleteTemplate(Long templateId);
}
