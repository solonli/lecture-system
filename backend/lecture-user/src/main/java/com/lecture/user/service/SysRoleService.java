package com.lecture.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lecture.user.entity.SysPermission;
import com.lecture.user.entity.SysRole;

import java.util.List;

/**
 * 角色服务接口
 */
public interface SysRoleService extends IService<SysRole> {

    /**
     * 获取角色权限列表
     */
    List<SysPermission> getRolePermissions(Long roleId);

    /**
     * 分配权限
     */
    boolean assignPermissions(Long roleId, List<Long> permissionIds);
}
