package com.lecture.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lecture.user.entity.SysPermission;
import com.lecture.user.entity.SysRolePermission;
import com.lecture.user.entity.SysUserRole;
import com.lecture.user.mapper.SysPermissionMapper;
import com.lecture.user.mapper.SysRolePermissionMapper;
import com.lecture.user.mapper.SysUserRoleMapper;
import com.lecture.user.service.SysPermissionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 权限服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysPermissionServiceImpl extends ServiceImpl<SysPermissionMapper, SysPermission> implements SysPermissionService {

    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRolePermissionMapper sysRolePermissionMapper;

    @Override
    public List<SysPermission> getPermissionTree() {
        // 查询所有启用的权限
        List<SysPermission> allPermissions = lambdaQuery()
                .eq(SysPermission::getStatus, 1)
                .orderByAsc(SysPermission::getSort)
                .list();
        // 构建树形结构
        return buildTree(allPermissions, 0L);
    }

    /**
     * 递归构建权限树
     */
    private List<SysPermission> buildTree(List<SysPermission> allPermissions, Long parentId) {
        List<SysPermission> tree = new ArrayList<>();
        for (SysPermission permission : allPermissions) {
            if (parentId.equals(permission.getParentId())) {
                tree.add(permission);
            }
        }
        return tree;
    }

    @Override
    public List<String> getUserPermissionCodes(Long userId) {
        // 查询用户角色
        List<SysUserRole> userRoles = sysUserRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId)
        );
        if (CollectionUtils.isEmpty(userRoles)) {
            return List.of();
        }
        List<Long> roleIds = userRoles.stream()
                .map(SysUserRole::getRoleId)
                .collect(Collectors.toList());

        // 查询角色权限关联
        List<SysRolePermission> rolePermissions = sysRolePermissionMapper.selectList(
                new LambdaQueryWrapper<SysRolePermission>().in(SysRolePermission::getRoleId, roleIds)
        );
        if (CollectionUtils.isEmpty(rolePermissions)) {
            return List.of();
        }
        List<Long> permissionIds = rolePermissions.stream()
                .map(SysRolePermission::getPermissionId)
                .distinct()
                .collect(Collectors.toList());

        // 查询权限编码
        List<SysPermission> permissions = baseMapper.selectBatchIds(permissionIds);
        return permissions.stream()
                .map(SysPermission::getCode)
                .collect(Collectors.toList());
    }
}
