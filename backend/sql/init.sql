-- ============================================================
-- 讲座管理系统 - 数据库初始化脚本
-- Database: lecture_system
-- ============================================================

CREATE DATABASE IF NOT EXISTS `lecture_system` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `lecture_system`;

-- ============================================================
-- 1. 用户相关表
-- ============================================================

-- 用户表
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(64) NOT NULL COMMENT '用户名',
    `password` VARCHAR(128) NOT NULL COMMENT '密码(BCrypt加密)',
    `real_name` VARCHAR(64) DEFAULT NULL COMMENT '真实姓名',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
    `avatar` VARCHAR(512) DEFAULT NULL COMMENT '头像URL',
    `role` VARCHAR(32) NOT NULL DEFAULT 'STUDENT' COMMENT '角色: ADMIN/SUB_ADMIN/STUDENT/EXPERT',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_phone` (`phone`),
    UNIQUE KEY `uk_email` (`email`),
    KEY `idx_role` (`role`),
    KEY `idx_status` (`status`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 角色表
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `role_name` VARCHAR(64) NOT NULL COMMENT '角色名称',
    `role_code` VARCHAR(64) NOT NULL COMMENT '角色编码',
    `description` VARCHAR(256) DEFAULT NULL COMMENT '角色描述',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- 权限表
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '权限ID',
    `permission_name` VARCHAR(64) NOT NULL COMMENT '权限名称',
    `permission_code` VARCHAR(128) NOT NULL COMMENT '权限编码',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父权限ID',
    `type` VARCHAR(16) NOT NULL DEFAULT 'MENU' COMMENT '类型: MENU/BUTTON/API',
    `sort` INT NOT NULL DEFAULT 0 COMMENT '排序',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_permission_code` (`permission_code`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表';

-- 角色权限关联表
DROP TABLE IF EXISTS `sys_role_permission`;
CREATE TABLE `sys_role_permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT NOT NULL COMMENT '权限ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
    KEY `idx_role_id` (`role_id`),
    KEY `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';

-- 用户角色关联表
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- 操作日志表
DROP TABLE IF EXISTS `sys_operation_log`;
CREATE TABLE `sys_operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '操作用户ID',
    `username` VARCHAR(64) DEFAULT NULL COMMENT '操作用户名',
    `module` VARCHAR(64) DEFAULT NULL COMMENT '操作模块',
    `operation` VARCHAR(256) DEFAULT NULL COMMENT '操作描述',
    `method` VARCHAR(256) DEFAULT NULL COMMENT '请求方法',
    `request_url` VARCHAR(512) DEFAULT NULL COMMENT '请求URL',
    `request_params` TEXT DEFAULT NULL COMMENT '请求参数',
    `response_result` TEXT DEFAULT NULL COMMENT '响应结果',
    `ip` VARCHAR(64) DEFAULT NULL COMMENT 'IP地址',
    `user_agent` VARCHAR(512) DEFAULT NULL COMMENT 'User-Agent',
    `duration` BIGINT DEFAULT NULL COMMENT '执行时长(ms)',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-失败, 1-成功',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_module` (`module`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- ============================================================
-- 2. 专家相关表
-- ============================================================

-- 专家信息表
DROP TABLE IF EXISTS `expert_info`;
CREATE TABLE `expert_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '专家ID',
    `user_id` BIGINT NOT NULL COMMENT '关联用户ID',
    `name` VARCHAR(64) NOT NULL COMMENT '专家姓名',
    `title` VARCHAR(128) DEFAULT NULL COMMENT '职称',
    `research_field` VARCHAR(256) DEFAULT NULL COMMENT '研究领域',
    `organization` VARCHAR(256) DEFAULT NULL COMMENT '所属机构',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `email` VARCHAR(128) DEFAULT NULL COMMENT '联系邮箱',
    `avatar` VARCHAR(512) DEFAULT NULL COMMENT '头像URL',
    `bio` TEXT DEFAULT NULL COMMENT '个人简介',
    `status` VARCHAR(16) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE/INACTIVE',
    `booking_status` VARCHAR(16) NOT NULL DEFAULT 'AVAILABLE' COMMENT '预约状态: AVAILABLE/UNAVAILABLE',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    KEY `idx_name` (`name`),
    KEY `idx_research_field` (`research_field`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='专家信息表';

-- 专家标签表
DROP TABLE IF EXISTS `expert_tag`;
CREATE TABLE `expert_tag` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '标签ID',
    `expert_id` BIGINT NOT NULL COMMENT '专家ID',
    `tag_name` VARCHAR(64) NOT NULL COMMENT '标签名称',
    `tag_type` VARCHAR(16) NOT NULL DEFAULT 'MANUAL' COMMENT '标签类型: AUTO/MANUAL',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_expert_id` (`expert_id`),
    KEY `idx_tag_name` (`tag_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='专家标签表';

-- ============================================================
-- 3. 讲座相关表
-- ============================================================

-- 讲座信息表
DROP TABLE IF EXISTS `lecture_info`;
CREATE TABLE `lecture_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '讲座ID',
    `title` VARCHAR(256) NOT NULL COMMENT '讲座标题',
    `description` TEXT DEFAULT NULL COMMENT '讲座描述',
    `cover_image` VARCHAR(512) DEFAULT NULL COMMENT '封面图片URL',
    `category` VARCHAR(32) NOT NULL DEFAULT 'OTHER' COMMENT '分类: ACADEMIC/CAREER/MENTAL_HEALTH/SKILL_TRAINING/OTHER',
    `type` VARCHAR(16) NOT NULL DEFAULT 'OFFLINE' COMMENT '类型: ONLINE/OFFLINE/HYBRID',
    `start_time` DATETIME NOT NULL COMMENT '开始时间',
    `end_time` DATETIME NOT NULL COMMENT '结束时间',
    `location` VARCHAR(256) DEFAULT NULL COMMENT '线下地点',
    `online_url` VARCHAR(512) DEFAULT NULL COMMENT '线上地址',
    `live_push_url` VARCHAR(512) DEFAULT NULL COMMENT '直播推流地址',
    `live_pull_url` VARCHAR(512) DEFAULT NULL COMMENT '直播拉流地址',
    `capacity` INT NOT NULL DEFAULT 200 COMMENT '容纳人数',
    `enrolled_count` INT NOT NULL DEFAULT 0 COMMENT '已报名人数',
    `sign_in_count` INT NOT NULL DEFAULT 0 COMMENT '已签到人数',
    `status` VARCHAR(16) NOT NULL DEFAULT 'DRAFT' COMMENT '状态: DRAFT/PUBLISHED/ENROLLING/IN_PROGRESS/ENDED/CANCELLED',
    `expert_id` BIGINT DEFAULT NULL COMMENT '主讲专家ID',
    `publisher_id` BIGINT NOT NULL COMMENT '发布人ID',
    `enrollment_start_time` DATETIME DEFAULT NULL COMMENT '报名开始时间',
    `enrollment_end_time` DATETIME DEFAULT NULL COMMENT '报名截止时间',
    `need_audit` TINYINT NOT NULL DEFAULT 0 COMMENT '是否需要审核: 0-否, 1-是',
    `allow_cancel` TINYINT NOT NULL DEFAULT 1 COMMENT '是否允许取消报名: 0-否, 1-是',
    `sign_in_duration` INT DEFAULT NULL COMMENT '签到有效时长(分钟)',
    `is_replay_enabled` TINYINT NOT NULL DEFAULT 0 COMMENT '是否开启回放: 0-否, 1-是',
    `replay_url` VARCHAR(512) DEFAULT NULL COMMENT '回放地址',
    `replay_expire_time` DATETIME DEFAULT NULL COMMENT '回放过期时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category`),
    KEY `idx_type` (`type`),
    KEY `idx_status` (`status`),
    KEY `idx_start_time` (`start_time`),
    KEY `idx_expert_id` (`expert_id`),
    KEY `idx_publisher_id` (`publisher_id`),
    KEY `idx_enrollment_time` (`enrollment_start_time`, `enrollment_end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='讲座信息表';

-- 讲座资料表
DROP TABLE IF EXISTS `lecture_material`;
CREATE TABLE `lecture_material` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '资料ID',
    `lecture_id` BIGINT NOT NULL COMMENT '讲座ID',
    `material_name` VARCHAR(256) NOT NULL COMMENT '资料名称',
    `material_type` VARCHAR(16) NOT NULL DEFAULT 'DOCUMENT' COMMENT '资料类型: VIDEO/AUDIO/DOCUMENT/IMAGE/OTHER',
    `file_url` VARCHAR(512) NOT NULL COMMENT '文件URL',
    `file_size` BIGINT DEFAULT NULL COMMENT '文件大小(字节)',
    `upload_user_id` BIGINT NOT NULL COMMENT '上传用户ID',
    `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序',
    `download_count` INT NOT NULL DEFAULT 0 COMMENT '下载次数',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_lecture_id` (`lecture_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='讲座资料表';

-- 讲座标签表
DROP TABLE IF EXISTS `lecture_tag`;
CREATE TABLE `lecture_tag` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '标签ID',
    `lecture_id` BIGINT NOT NULL COMMENT '讲座ID',
    `tag_name` VARCHAR(64) NOT NULL COMMENT '标签名称',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_lecture_id` (`lecture_id`),
    KEY `idx_tag_name` (`tag_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='讲座标签表';

-- ============================================================
-- 4. 报名签到相关表
-- ============================================================

-- 报名记录表
DROP TABLE IF EXISTS `enrollment`;
CREATE TABLE `enrollment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '报名ID',
    `lecture_id` BIGINT NOT NULL COMMENT '讲座ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `status` VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING/APPROVED/REJECTED/CANCELLED/WAITLIST',
    `audit_remark` VARCHAR(256) DEFAULT NULL COMMENT '审核备注',
    `enrolled_at` DATETIME DEFAULT NULL COMMENT '报名通过时间',
    `cancelled_at` DATETIME DEFAULT NULL COMMENT '取消时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_lecture_user` (`lecture_id`, `user_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='报名记录表';

-- 签到记录表
DROP TABLE IF EXISTS `sign_in_record`;
CREATE TABLE `sign_in_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '签到ID',
    `lecture_id` BIGINT NOT NULL COMMENT '讲座ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `sign_in_type` VARCHAR(16) NOT NULL DEFAULT 'QR_CODE' COMMENT '签到类型: QR_CODE/GPS/MANUAL',
    `sign_in_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '签到时间',
    `ip` VARCHAR(64) DEFAULT NULL COMMENT 'IP地址',
    `device_info` VARCHAR(256) DEFAULT NULL COMMENT '设备信息',
    `location_lat` DECIMAL(10, 6) DEFAULT NULL COMMENT '纬度',
    `location_lng` DECIMAL(10, 6) DEFAULT NULL COMMENT '经度',
    `qrcode_id` BIGINT DEFAULT NULL COMMENT '二维码ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_lecture_user` (`lecture_id`, `user_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_sign_in_time` (`sign_in_time`),
    KEY `idx_qrcode_id` (`qrcode_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='签到记录表';

-- 签到二维码表
DROP TABLE IF EXISTS `sign_in_qrcode`;
CREATE TABLE `sign_in_qrcode` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '二维码ID',
    `lecture_id` BIGINT NOT NULL COMMENT '讲座ID',
    `qrcode_token` VARCHAR(128) NOT NULL COMMENT '二维码Token',
    `refresh_interval` INT NOT NULL DEFAULT 60 COMMENT '刷新间隔(秒)',
    `expire_time` DATETIME NOT NULL COMMENT '过期时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_qrcode_token` (`qrcode_token`),
    KEY `idx_lecture_id` (`lecture_id`),
    KEY `idx_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='签到二维码表';

-- 黑名单表
DROP TABLE IF EXISTS `blacklist`;
CREATE TABLE `blacklist` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `reason` VARCHAR(512) DEFAULT NULL COMMENT '拉黑原因',
    `ban_start_time` DATETIME NOT NULL COMMENT '拉黑开始时间',
    `ban_end_time` DATETIME DEFAULT NULL COMMENT '拉黑结束时间(NULL表示永久)',
    `created_by` BIGINT NOT NULL COMMENT '操作人ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_ban_time` (`ban_start_time`, `ban_end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='黑名单表';

-- ============================================================
-- 5. 评价互动相关表
-- ============================================================

-- 评价表
DROP TABLE IF EXISTS `review`;
CREATE TABLE `review` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评价ID',
    `lecture_id` BIGINT NOT NULL COMMENT '讲座ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `rating` TINYINT NOT NULL COMMENT '评分(1-5)',
    `content` TEXT DEFAULT NULL COMMENT '评价内容',
    `is_anonymous` TINYINT NOT NULL DEFAULT 0 COMMENT '是否匿名: 0-否, 1-是',
    `status` VARCHAR(16) NOT NULL DEFAULT 'NORMAL' COMMENT '状态: NORMAL/HIDDEN/DELETED',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_lecture_id` (`lecture_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_rating` (`rating`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评价表';

-- 评论/留言表
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `lecture_id` BIGINT NOT NULL COMMENT '讲座ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `parent_id` BIGINT DEFAULT NULL COMMENT '父评论ID(NULL为顶级评论)',
    `content` TEXT NOT NULL COMMENT '评论内容',
    `status` VARCHAR(16) NOT NULL DEFAULT 'NORMAL' COMMENT '状态: NORMAL/HIDDEN/DELETED',
    `like_count` INT NOT NULL DEFAULT 0 COMMENT '点赞数',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_lecture_id` (`lecture_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_status` (`status`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论表';

-- 评论点赞表
DROP TABLE IF EXISTS `comment_like`;
CREATE TABLE `comment_like` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `comment_id` BIGINT NOT NULL COMMENT '评论ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_comment_user` (`comment_id`, `user_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论点赞表';

-- ============================================================
-- 6. 通知消息相关表
-- ============================================================

-- 通知表
DROP TABLE IF EXISTS `notification`;
CREATE TABLE `notification` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '通知ID',
    `user_id` BIGINT NOT NULL COMMENT '接收用户ID',
    `title` VARCHAR(256) NOT NULL COMMENT '通知标题',
    `content` TEXT DEFAULT NULL COMMENT '通知内容',
    `type` VARCHAR(16) NOT NULL DEFAULT 'SYSTEM' COMMENT '类型: SYSTEM/LECTURE/ENROLLMENT/SIGN_IN/REPLY',
    `is_read` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读: 0-未读, 1-已读',
    `related_id` BIGINT DEFAULT NULL COMMENT '关联ID',
    `related_type` VARCHAR(32) DEFAULT NULL COMMENT '关联类型',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_type` (`type`),
    KEY `idx_is_read` (`is_read`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知表';

-- 通知模板表
DROP TABLE IF EXISTS `notification_template`;
CREATE TABLE `notification_template` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '模板ID',
    `template_code` VARCHAR(64) NOT NULL COMMENT '模板编码',
    `template_name` VARCHAR(128) NOT NULL COMMENT '模板名称',
    `title_template` VARCHAR(256) NOT NULL COMMENT '标题模板',
    `content_template` TEXT NOT NULL COMMENT '内容模板',
    `channel` VARCHAR(16) NOT NULL DEFAULT 'IN_APP' COMMENT '渠道: IN_APP/WECHAT/EMAIL',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_template_code` (`template_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知模板表';

-- ============================================================
-- 7. 数据统计相关表
-- ============================================================

-- 用户行为记录表
DROP TABLE IF EXISTS `user_behavior`;
CREATE TABLE `user_behavior` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '行为ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `behavior_type` VARCHAR(16) NOT NULL COMMENT '行为类型: VIEW/ENROLL/SIGN_IN/REVIEW/LIKE/COLLECT/SHARE',
    `target_id` BIGINT NOT NULL COMMENT '目标ID',
    `target_type` VARCHAR(16) NOT NULL COMMENT '目标类型: LECTURE/EXPERT/COMMENT',
    `duration` INT DEFAULT NULL COMMENT '停留时长(秒)',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_behavior_type` (`behavior_type`),
    KEY `idx_target` (`target_id`, `target_type`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户行为记录表';

-- 讲座统计表
DROP TABLE IF EXISTS `lecture_statistics`;
CREATE TABLE `lecture_statistics` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '统计ID',
    `lecture_id` BIGINT NOT NULL COMMENT '讲座ID',
    `view_count` INT NOT NULL DEFAULT 0 COMMENT '浏览量',
    `enroll_count` INT NOT NULL DEFAULT 0 COMMENT '报名数',
    `sign_in_count` INT NOT NULL DEFAULT 0 COMMENT '签到数',
    `complete_count` INT NOT NULL DEFAULT 0 COMMENT '完播数',
    `avg_rating` DECIMAL(3, 2) DEFAULT NULL COMMENT '平均评分',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_lecture_id` (`lecture_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='讲座统计表';

-- ============================================================
-- 8. 收藏相关表
-- ============================================================

-- 用户收藏表
DROP TABLE IF EXISTS `user_collection`;
CREATE TABLE `user_collection` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `target_id` BIGINT NOT NULL COMMENT '目标ID',
    `target_type` VARCHAR(16) NOT NULL COMMENT '目标类型: LECTURE/EXPERT',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_target` (`user_id`, `target_id`, `target_type`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_target` (`target_id`, `target_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户收藏表';

-- ============================================================
-- 9. 证书相关表
-- ============================================================

-- 讲座证书表
DROP TABLE IF EXISTS `lecture_certificate`;
CREATE TABLE `lecture_certificate` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '证书ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `lecture_id` BIGINT NOT NULL COMMENT '讲座ID',
    `certificate_no` VARCHAR(64) NOT NULL COMMENT '证书编号',
    `certificate_url` VARCHAR(512) DEFAULT NULL COMMENT '证书文件URL',
    `issued_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '颁发时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_certificate_no` (`certificate_no`),
    UNIQUE KEY `uk_user_lecture` (`user_id`, `lecture_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_lecture_id` (`lecture_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='讲座证书表';

-- ============================================================
-- 初始数据
-- ============================================================

-- 基础角色
INSERT INTO `sys_role` (`id`, `role_name`, `role_code`, `description`) VALUES
(1, '超级管理员', 'ADMIN', '系统超级管理员，拥有所有权限'),
(2, '子管理员', 'SUB_ADMIN', '子管理员，拥有部分管理权限'),
(3, '学生', 'STUDENT', '普通学生用户'),
(4, '专家', 'EXPERT', '讲座专家');

-- 基础权限 - 菜单
INSERT INTO `sys_permission` (`id`, `permission_name`, `permission_code`, `parent_id`, `type`, `sort`) VALUES
-- 用户管理
(1, '用户管理', 'system:user', 0, 'MENU', 1),
(2, '用户列表', 'system:user:list', 1, 'BUTTON', 1),
(3, '用户新增', 'system:user:add', 1, 'BUTTON', 2),
(4, '用户编辑', 'system:user:edit', 1, 'BUTTON', 3),
(5, '用户删除', 'system:user:delete', 1, 'BUTTON', 4),
(6, '用户导出', 'system:user:export', 1, 'BUTTON', 5),
-- 角色管理
(7, '角色管理', 'system:role', 0, 'MENU', 2),
(8, '角色列表', 'system:role:list', 7, 'BUTTON', 1),
(9, '角色新增', 'system:role:add', 7, 'BUTTON', 2),
(10, '角色编辑', 'system:role:edit', 7, 'BUTTON', 3),
(11, '角色删除', 'system:role:delete', 7, 'BUTTON', 4),
-- 讲座管理
(12, '讲座管理', 'lecture:manage', 0, 'MENU', 3),
(13, '讲座列表', 'lecture:list', 12, 'BUTTON', 1),
(14, '讲座发布', 'lecture:publish', 12, 'BUTTON', 2),
(15, '讲座编辑', 'lecture:edit', 12, 'BUTTON', 3),
(16, '讲座删除', 'lecture:delete', 12, 'BUTTON', 4),
(17, '讲座审核', 'lecture:audit', 12, 'BUTTON', 5),
-- 专家管理
(18, '专家管理', 'expert:manage', 0, 'MENU', 4),
(19, '专家列表', 'expert:list', 18, 'BUTTON', 1),
(20, '专家审核', 'expert:audit', 18, 'BUTTON', 2),
(21, '专家编辑', 'expert:edit', 18, 'BUTTON', 3),
-- 报名管理
(22, '报名管理', 'enrollment:manage', 0, 'MENU', 5),
(23, '报名列表', 'enrollment:list', 22, 'BUTTON', 1),
(24, '报名审核', 'enrollment:audit', 22, 'BUTTON', 2),
-- 签到管理
(25, '签到管理', 'signin:manage', 0, 'MENU', 6),
(26, '签到记录', 'signin:record', 25, 'BUTTON', 1),
-- 评价管理
(27, '评价管理', 'review:manage', 0, 'MENU', 7),
(28, '评价列表', 'review:list', 27, 'BUTTON', 1),
(29, '评价审核', 'review:audit', 27, 'BUTTON', 2),
-- 统计分析
(30, '统计分析', 'statistics:manage', 0, 'MENU', 8),
(31, '数据概览', 'statistics:overview', 30, 'BUTTON', 1),
(32, '讲座统计', 'statistics:lecture', 30, 'BUTTON', 2),
(33, '用户统计', 'statistics:user', 30, 'BUTTON', 3),
-- 通知管理
(34, '通知管理', 'notification:manage', 0, 'MENU', 9),
(35, '通知列表', 'notification:list', 34, 'BUTTON', 1),
(36, '通知发送', 'notification:send', 34, 'BUTTON', 2),
-- 系统管理
(37, '系统管理', 'system:config', 0, 'MENU', 10),
(38, '操作日志', 'system:log', 37, 'BUTTON', 1),
(39, '黑名单管理', 'system:blacklist', 37, 'BUTTON', 2);

-- 管理员角色拥有所有权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, `id` FROM `sys_permission`;

-- 子管理员权限 (部分)
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(2, 12), (2, 13), (2, 14), (2, 15), (2, 17),
(2, 18), (2, 19), (2, 20),
(2, 22), (2, 23), (2, 24),
(2, 25), (2, 26),
(2, 27), (2, 28), (2, 29),
(2, 30), (2, 31), (2, 32), (2, 33),
(2, 34), (2, 35), (2, 36);

-- 管理员账号 (密码: admin123, BCrypt加密)
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `phone`, `email`, `role`, `status`) VALUES
(1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '系统管理员', '13800000001', 'admin@lecture.com', 'ADMIN', 1);

-- 管理员角色关联
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (1, 1);

-- 通知模板初始数据
INSERT INTO `notification_template` (`template_code`, `template_name`, `title_template`, `content_template`, `channel`) VALUES
('ENROLLMENT_SUCCESS', '报名成功通知', '报名成功 - {lectureTitle}', '您已成功报名讲座「{lectureTitle}」，讲座时间：{startTime}，地点：{location}。请准时参加！', 'IN_APP'),
('ENROLLMENT_AUDIT', '报名审核通知', '报名审核结果 - {lectureTitle}', '您报名的讲座「{lectureTitle}」{auditResult}。{auditRemark}', 'IN_APP'),
('LECTURE_REMINDER', '讲座提醒', '讲座即将开始 - {lectureTitle}', '您报名的讲座「{lectureTitle}」将于{startTime}开始，请提前做好准备。', 'IN_APP'),
('LECTURE_CANCEL', '讲座取消通知', '讲座取消 - {lectureTitle}', '很抱歉，讲座「{lectureTitle}」因{reason}已取消。', 'IN_APP'),
('LECTURE_PUBLISH', '新讲座发布', '新讲座发布 - {lectureTitle}', '新讲座「{lectureTitle}」已发布，讲座时间：{startTime}，欢迎报名参加！', 'IN_APP'),
('SIGN_IN_SUCCESS', '签到成功通知', '签到成功 - {lectureTitle}', '您已成功签到讲座「{lectureTitle}」。', 'IN_APP'),
('CERTIFICATE_ISSUED', '证书颁发通知', '证书已颁发 - {lectureTitle}', '恭喜！您已完成讲座「{lectureTitle}」，参与证书已生成，证书编号：{certificateNo}。', 'IN_APP');
