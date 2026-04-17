package com.lecture.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lecture.user.entity.SysPermission;

import java.util.List;

/**
 * 权限服务接口
 */
public interface SysPermissionService extends IService<SysPermission> {

    /**
     * 获取权限树
     */
    List<SysPermission> getPermissionTree();

    /**
     * 获取用户权限编码列表
     */
    List<String> getUserPermissionCodes(Long userId);
}
