package com.lecture.user.controller;

import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.exception.BusinessException;
import com.lecture.common.result.PageResult;
import com.lecture.common.result.R;
import com.lecture.user.dto.UserCreateDTO;
import com.lecture.user.dto.UserUpdateDTO;
import com.lecture.user.entity.SysPermission;
import com.lecture.user.entity.SysRole;
import com.lecture.user.entity.SysUser;
import com.lecture.user.service.SysUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理Controller
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final SysUserService sysUserService;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    /**
     * 获取用户列表(分页)
     */
    @GetMapping
    public R<PageResult<SysUser>> getUserList(PageQueryDTO query) {
        PageResult<SysUser> result = sysUserService.getUserList(query);
        return R.ok(result);
    }

    /**
     * 获取用户详情
     */
    @GetMapping("/{id}")
    public R<SysUser> getUserById(@PathVariable Long id) {
        SysUser user = sysUserService.getById(id);
        if (user == null) {
            throw new BusinessException(BusinessException.ErrorCode.USER_NOT_FOUND);
        }
        user.setPassword(null);
        return R.ok(user);
    }

    /**
     * 根据用户名查询用户（内部调用）
     */
    @GetMapping("/username/{username}")
    public R<SysUser> getUserByUsername(@PathVariable String username) {
        SysUser user = sysUserService.findByUsername(username);
        if (user == null) {
            return R.notFound();
        }
        return R.ok(user);
    }

    /**
     * 根据手机号查询用户（内部调用）
     */
    @GetMapping("/phone/{phone}")
    public R<SysUser> getUserByPhone(@PathVariable String phone) {
        SysUser user = sysUserService.findByPhone(phone);
        if (user == null) {
            return R.notFound();
        }
        return R.ok(user);
    }

    /**
     * 记录登录信息（内部调用）
     */
    @PostMapping("/{id}/record-login")
    public R<Void> recordLogin(@PathVariable Long id, @RequestParam String ip) {
        sysUserService.recordLogin(id, ip);
        return R.ok();
    }

    /**
     * 创建用户(管理员)
     */
    @PostMapping
    public R<SysUser> createUser(@Valid @RequestBody UserCreateDTO dto) {
        SysUser user = new SysUser();
        BeanUtils.copyProperties(dto, user);
        // BCrypt加密密码
        user.setPassword(bCryptPasswordEncoder.encode(dto.getPassword()));
        SysUser created = sysUserService.createUser(user);
        created.setPassword(null);
        return R.ok(created);
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/{id}")
    public R<Void> updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateDTO dto) {
        SysUser user = new SysUser();
        user.setId(id);
        BeanUtils.copyProperties(dto, user);
        sysUserService.updateUser(user);
        return R.ok();
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public R<Void> deleteUser(@PathVariable Long id) {
        sysUserService.removeById(id);
        return R.ok();
    }

    /**
     * 更新用户状态
     */
    @PutMapping("/{id}/status")
    public R<Void> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        sysUserService.updateUserStatus(id, status);
        return R.ok();
    }

    /**
     * 重置密码
     */
    @PutMapping("/{id}/reset-password")
    public R<Void> resetPassword(@PathVariable Long id, @RequestParam String newPassword) {
        String encodedPassword = bCryptPasswordEncoder.encode(newPassword);
        sysUserService.resetPassword(id, encodedPassword);
        return R.ok();
    }

    /**
     * 批量导入用户
     */
    @PostMapping("/batch-import")
    public R<Integer> batchImportUsers(@Valid @RequestBody List<UserCreateDTO> users) {
        List<SysUser> sysUsers = users.stream().map(dto -> {
            SysUser user = new SysUser();
            BeanUtils.copyProperties(dto, user);
            user.setPassword(bCryptPasswordEncoder.encode(dto.getPassword()));
            return user;
        }).toList();
        int count = sysUserService.batchImportUsers(sysUsers);
        return R.ok("成功导入" + count + "个用户", count);
    }

    /**
     * 批量删除用户
     */
    @PostMapping("/batch-delete")
    public R<Void> batchDeleteUsers(@RequestBody List<Long> ids) {
        sysUserService.removeByIds(ids);
        return R.ok();
    }

    /**
     * 获取用户权限
     */
    @GetMapping("/{id}/permissions")
    public R<List<SysPermission>> getUserPermissions(@PathVariable Long id) {
        List<SysPermission> permissions = sysUserService.getUserPermissions(id);
        return R.ok(permissions);
    }

    /**
     * 分配角色
     */
    @PutMapping("/{id}/roles")
    public R<Void> assignRoles(@PathVariable Long id, @RequestBody List<Long> roleIds) {
        sysUserService.assignRoles(id, roleIds);
        return R.ok();
    }

    /**
     * 获取用户角色
     */
    @GetMapping("/{id}/roles")
    public R<List<SysRole>> getUserRoles(@PathVariable Long id) {
        List<SysRole> roles = sysUserService.getUserRoles(id);
        return R.ok(roles);
    }
}
