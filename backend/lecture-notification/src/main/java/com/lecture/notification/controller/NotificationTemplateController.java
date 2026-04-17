package com.lecture.notification.controller;

import com.lecture.common.result.R;
import com.lecture.notification.dto.NotificationTemplateDTO;
import com.lecture.notification.entity.NotificationTemplate;
import com.lecture.notification.service.NotificationTemplateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 通知模板管理控制器（管理员）
 */
@RestController
@RequestMapping("/api/v1/notification-templates")
@RequiredArgsConstructor
public class NotificationTemplateController {

    private final NotificationTemplateService notificationTemplateService;

    /**
     * 获取模板列表
     */
    @GetMapping
    public R<List<NotificationTemplate>> getAllTemplates() {
        return R.ok(notificationTemplateService.getAllTemplates());
    }

    /**
     * 创建模板
     */
    @PostMapping
    public R<NotificationTemplate> createTemplate(@RequestBody @Valid NotificationTemplateDTO dto) {
        NotificationTemplate template = new NotificationTemplate();
        template.setTemplateCode(dto.getTemplateCode());
        template.setTemplateName(dto.getTemplateName());
        template.setTitleTemplate(dto.getTitleTemplate());
        template.setContentTemplate(dto.getContentTemplate());
        template.setChannel(dto.getChannel());
        return R.ok(notificationTemplateService.createTemplate(template));
    }

    /**
     * 更新模板
     */
    @PutMapping("/{id}")
    public R<Void> updateTemplate(@PathVariable Long id,
                                   @RequestBody @Valid NotificationTemplateDTO dto) {
        NotificationTemplate template = new NotificationTemplate();
        template.setId(id);
        template.setTemplateName(dto.getTemplateName());
        template.setTitleTemplate(dto.getTitleTemplate());
        template.setContentTemplate(dto.getContentTemplate());
        template.setChannel(dto.getChannel());
        notificationTemplateService.updateTemplate(template);
        return R.ok();
    }

    /**
     * 删除模板
     */
    @DeleteMapping("/{id}")
    public R<Void> deleteTemplate(@PathVariable Long id) {
        notificationTemplateService.deleteTemplate(id);
        return R.ok();
    }
}
