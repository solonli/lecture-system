package com.lecture.notification.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lecture.common.exception.BusinessException;
import com.lecture.notification.entity.NotificationTemplate;
import com.lecture.notification.mapper.NotificationTemplateMapper;
import com.lecture.notification.service.NotificationTemplateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 通知模板服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationTemplateServiceImpl implements NotificationTemplateService {

    private final NotificationTemplateMapper notificationTemplateMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public NotificationTemplate createTemplate(NotificationTemplate template) {
        // 检查编码是否已存在
        LambdaQueryWrapper<NotificationTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NotificationTemplate::getTemplateCode, template.getTemplateCode());
        if (notificationTemplateMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("模板编码已存在");
        }

        template.setCreatedAt(LocalDateTime.now());
        notificationTemplateMapper.insert(template);
        log.info("创建通知模板: {}", template.getTemplateCode());
        return template;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTemplate(NotificationTemplate template) {
        NotificationTemplate existing = notificationTemplateMapper.selectById(template.getId());
        if (existing == null) {
            throw new BusinessException("模板不存在");
        }

        // 更新字段
        if (template.getTemplateName() != null) {
            existing.setTemplateName(template.getTemplateName());
        }
        if (template.getTitleTemplate() != null) {
            existing.setTitleTemplate(template.getTitleTemplate());
        }
        if (template.getContentTemplate() != null) {
            existing.setContentTemplate(template.getContentTemplate());
        }
        if (template.getChannel() != null) {
            existing.setChannel(template.getChannel());
        }

        notificationTemplateMapper.updateById(existing);
        log.info("更新通知模板: {}", template.getId());
    }

    @Override
    public NotificationTemplate getTemplateByCode(String code) {
        LambdaQueryWrapper<NotificationTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NotificationTemplate::getTemplateCode, code);
        NotificationTemplate template = notificationTemplateMapper.selectOne(wrapper);
        if (template == null) {
            throw new BusinessException("模板不存在: " + code);
        }
        return template;
    }

    @Override
    public List<NotificationTemplate> getAllTemplates() {
        LambdaQueryWrapper<NotificationTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(NotificationTemplate::getCreatedAt);
        return notificationTemplateMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTemplate(Long templateId) {
        NotificationTemplate template = notificationTemplateMapper.selectById(templateId);
        if (template == null) {
            throw new BusinessException("模板不存在");
        }
        notificationTemplateMapper.deleteById(templateId);
        log.info("删除通知模板: {}", templateId);
    }
}
