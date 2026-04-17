package com.lecture.user.controller;

import com.lecture.common.exception.BusinessException;
import com.lecture.common.result.R;
import com.lecture.user.dto.PermissionCreateDTO;
import com.lecture.user.dto.PermissionUpdateDTO;
import com.lecture.user.entity.SysPermission;
import com.lecture.user.service.SysPermissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 权限管理Controller
 */
@RestController
@RequestMapping("/api/v1/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final SysPermissionService sysPermissionService;

    /**
     * 获取权限树
     */
    @GetMapping("/tree")
    public R<List<SysPermission>> getPermissionTree() {
        List<SysPermission> tree = sysPermissionService.getPermissionTree();
        return R.ok(tree);
    }

    /**
     * 获取权限列表
     */
    @GetMapping
    public R<List<SysPermission>> getPermissionList() {
        List<SysPermission> permissions = sysPermissionService.list();
        return R.ok(permissions);
    }

    /**
     * 创建权限
     */
    @PostMapping
    public R<SysPermission> createPermission(@Valid @RequestBody PermissionCreateDTO dto) {
        SysPermission permission = new SysPermission();
        BeanUtils.copyProperties(dto, permission);
        if (permission.getParentId() == null) {
            permission.setParentId(0L);
        }
        permission.setStatus(1);
        permission.setCreatedAt(LocalDateTime.now());
        permission.setUpdatedAt(LocalDateTime.now());
        sysPermissionService.save(permission);
        return R.ok(permission);
    }

    /**
     * 更新权限
     */
    @PutMapping("/{id}")
    public R<Void> updatePermission(@PathVariable Long id, @Valid @RequestBody PermissionUpdateDTO dto) {
        SysPermission existPermission = sysPermissionService.getById(id);
        if (existPermission == null) {
            throw new BusinessException("权限不存在");
        }
        SysPermission permission = new SysPermission();
        permission.setId(id);
        BeanUtils.copyProperties(dto, permission);
        permission.setUpdatedAt(LocalDateTime.now());
        sysPermissionService.updateById(permission);
        return R.ok();
    }

    /**
     * 删除权限
     */
    @DeleteMapping("/{id}")
    public R<Void> deletePermission(@PathVariable Long id) {
        sysPermissionService.removeById(id);
        return R.ok();
    }
}
