package com.lecture.user.controller;

import com.lecture.common.exception.BusinessException;
import com.lecture.common.result.R;
import com.lecture.user.dto.RoleCreateDTO;
import com.lecture.user.dto.RoleUpdateDTO;
import com.lecture.user.entity.SysPermission;
import com.lecture.user.entity.SysRole;
import com.lecture.user.service.SysRoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 角色管理Controller
 */
@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
public class RoleController {

    private final SysRoleService sysRoleService;

    /**
     * 获取角色列表
     */
    @GetMapping
    public R<List<SysRole>> getRoleList() {
        List<SysRole> roles = sysRoleService.list();
        return R.ok(roles);
    }

    /**
     * 获取角色详情
     */
    @GetMapping("/{id}")
    public R<SysRole> getRoleById(@PathVariable Long id) {
        SysRole role = sysRoleService.getById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        return R.ok(role);
    }

    /**
     * 创建角色
     */
    @PostMapping
    public R<SysRole> createRole(@Valid @RequestBody RoleCreateDTO dto) {
        SysRole role = new SysRole();
        BeanUtils.copyProperties(dto, role);
        role.setStatus(1);
        role.setCreatedAt(LocalDateTime.now());
        role.setUpdatedAt(LocalDateTime.now());
        sysRoleService.save(role);
        return R.ok(role);
    }

    /**
     * 更新角色
     */
    @PutMapping("/{id}")
    public R<Void> updateRole(@PathVariable Long id, @Valid @RequestBody RoleUpdateDTO dto) {
        SysRole existRole = sysRoleService.getById(id);
        if (existRole == null) {
            throw new BusinessException("角色不存在");
        }
        SysRole role = new SysRole();
        role.setId(id);
        BeanUtils.copyProperties(dto, role);
        role.setUpdatedAt(LocalDateTime.now());
        sysRoleService.updateById(role);
        return R.ok();
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    public R<Void> deleteRole(@PathVariable Long id) {
        sysRoleService.removeById(id);
        return R.ok();
    }

    /**
     * 分配权限
     */
    @PutMapping("/{id}/permissions")
    public R<Void> assignPermissions(@PathVariable Long id, @RequestBody List<Long> permissionIds) {
        sysRoleService.assignPermissions(id, permissionIds);
        return R.ok();
    }

    /**
     * 获取角色权限
     */
    @GetMapping("/{id}/permissions")
    public R<List<SysPermission>> getRolePermissions(@PathVariable Long id) {
        List<SysPermission> permissions = sysRoleService.getRolePermissions(id);
        return R.ok(permissions);
    }
}
