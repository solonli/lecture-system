package com.lecture.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.user.entity.SysPermission;
import com.lecture.user.entity.SysRole;
import com.lecture.user.entity.SysUser;

import java.util.List;

/**
 * 用户服务接口
 */
public interface SysUserService extends IService<SysUser> {

    /**
     * 根据用户名查询用户
     */
    SysUser findByUsername(String username);

    /**
     * 根据手机号查询用户
     */
    SysUser findByPhone(String phone);

    /**
     * 创建用户
     */
    SysUser createUser(SysUser user);

    /**
     * 更新用户信息
     */
    boolean updateUser(SysUser user);

    /**
     * 更新用户状态
     */
    boolean updateUserStatus(Long userId, Integer status);

    /**
     * 重置密码
     */
    boolean resetPassword(Long userId, String newPassword);

    /**
     * 批量导入用户
     */
    int batchImportUsers(List<SysUser> users);

    /**
     * 分页查询用户列表
     */
    PageResult<SysUser> getUserList(PageQueryDTO query);

    /**
     * 获取用户权限列表
     */
    List<SysPermission> getUserPermissions(Long userId);

    /**
     * 获取用户角色列表
     */
    List<SysRole> getUserRoles(Long userId);

    /**
     * 分配角色
     */
    boolean assignRoles(Long userId, List<Long> roleIds);

    /**
     * 记录登录信息
     */
    void recordLogin(Long userId, String ip);
}
