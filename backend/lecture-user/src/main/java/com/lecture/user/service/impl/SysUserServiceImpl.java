package com.lecture.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lecture.common.constant.CommonConstant;
import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.exception.BusinessException;
import com.lecture.common.result.PageResult;
import com.lecture.user.entity.SysPermission;
import com.lecture.user.entity.SysRole;
import com.lecture.user.entity.SysRolePermission;
import com.lecture.user.entity.SysUser;
import com.lecture.user.entity.SysUserRole;
import com.lecture.user.mapper.SysPermissionMapper;
import com.lecture.user.mapper.SysRoleMapper;
import com.lecture.user.mapper.SysRolePermissionMapper;
import com.lecture.user.mapper.SysUserMapper;
import com.lecture.user.mapper.SysUserRoleMapper;
import com.lecture.user.service.SysUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysRolePermissionMapper sysRolePermissionMapper;
    private final SysPermissionMapper sysPermissionMapper;

    @Override
    public SysUser findByUsername(String username) {
        return lambdaQuery()
                .eq(SysUser::getUsername, username)
                .one();
    }

    @Override
    public SysUser findByPhone(String phone) {
        return lambdaQuery()
                .eq(SysUser::getPhone, phone)
                .one();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysUser createUser(SysUser user) {
        // 检查用户名唯一性
        SysUser existUser = findByUsername(user.getUsername());
        if (existUser != null) {
            throw new BusinessException(BusinessException.ErrorCode.USER_ALREADY_EXISTS);
        }
        // 检查手机号唯一性
        if (StringUtils.hasText(user.getPhone())) {
            SysUser phoneUser = findByPhone(user.getPhone());
            if (phoneUser != null) {
                throw new BusinessException(BusinessException.ErrorCode.USER_PHONE_EXISTS);
            }
        }
        // 设置默认值
        if (user.getStatus() == null) {
            user.setStatus(CommonConstant.STATUS_ENABLED);
        }
        if (!StringUtils.hasText(user.getRole())) {
            user.setRole("STUDENT");
        }
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        save(user);
        return user;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUser(SysUser user) {
        SysUser existUser = getById(user.getId());
        if (existUser == null) {
            throw new BusinessException(BusinessException.ErrorCode.USER_NOT_FOUND);
        }
        // 如果修改了手机号，检查唯一性
        if (StringUtils.hasText(user.getPhone()) && !user.getPhone().equals(existUser.getPhone())) {
            SysUser phoneUser = findByPhone(user.getPhone());
            if (phoneUser != null) {
                throw new BusinessException(BusinessException.ErrorCode.USER_PHONE_EXISTS);
            }
        }
        user.setUpdatedAt(LocalDateTime.now());
        return updateById(user);
    }

    @Override
    public boolean updateUserStatus(Long userId, Integer status) {
        SysUser user = getById(userId);
        if (user == null) {
            throw new BusinessException(BusinessException.ErrorCode.USER_NOT_FOUND);
        }
        SysUser update = new SysUser();
        update.setId(userId);
        update.setStatus(status);
        update.setUpdatedAt(LocalDateTime.now());
        return updateById(update);
    }

    @Override
    public boolean resetPassword(Long userId, String newPassword) {
        SysUser user = getById(userId);
        if (user == null) {
            throw new BusinessException(BusinessException.ErrorCode.USER_NOT_FOUND);
        }
        SysUser update = new SysUser();
        update.setId(userId);
        update.setPassword(newPassword);
        update.setUpdatedAt(LocalDateTime.now());
        return updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchImportUsers(List<SysUser> users) {
        int successCount = 0;
        for (SysUser user : users) {
            try {
                createUser(user);
                successCount++;
            } catch (Exception e) {
                log.warn("批量导入用户失败, username={}: {}", user.getUsername(), e.getMessage());
            }
        }
        return successCount;
    }

    @Override
    public PageResult<SysUser> getUserList(PageQueryDTO query) {
        Page<SysUser> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();

        // 关键词搜索
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w
                    .like(SysUser::getUsername, query.getKeyword())
                    .or().like(SysUser::getRealName, query.getKeyword())
                    .or().like(SysUser::getPhone, query.getKeyword())
            );
        }

        // 排序
        if (StringUtils.hasText(query.getSortBy())) {
            if ("asc".equalsIgnoreCase(query.getSortDirection())) {
                wrapper.orderByAsc(SysUser::getCreatedAt);
            } else {
                wrapper.orderByDesc(SysUser::getCreatedAt);
            }
        } else {
            wrapper.orderByDesc(SysUser::getCreatedAt);
        }

        Page<SysUser> result = page(page, wrapper);
        // 清除密码字段
        result.getRecords().forEach(u -> u.setPassword(null));
        return PageResult.of(result.getRecords(), result.getTotal(), (int) result.getSize(), (int) result.getCurrent());
    }

    @Override
    public List<SysPermission> getUserPermissions(Long userId) {
        // 查询用户角色
        List<SysUserRole> userRoles = sysUserRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId)
        );
        if (CollectionUtils.isEmpty(userRoles)) {
            return List.of();
        }
        List<Long> roleIds = userRoles.stream().map(SysUserRole::getRoleId).collect(Collectors.toList());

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

        // 查询权限详情
        return sysPermissionMapper.selectBatchIds(permissionIds);
    }

    @Override
    public List<SysRole> getUserRoles(Long userId) {
        List<SysUserRole> userRoles = sysUserRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId)
        );
        if (CollectionUtils.isEmpty(userRoles)) {
            return List.of();
        }
        List<Long> roleIds = userRoles.stream().map(SysUserRole::getRoleId).collect(Collectors.toList());
        return sysRoleMapper.selectBatchIds(roleIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignRoles(Long userId, List<Long> roleIds) {
        SysUser user = getById(userId);
        if (user == null) {
            throw new BusinessException(BusinessException.ErrorCode.USER_NOT_FOUND);
        }
        // 删除原有角色关联
        sysUserRoleMapper.delete(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId)
        );
        // 新增角色关联
        if (!CollectionUtils.isEmpty(roleIds)) {
            for (Long roleId : roleIds) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                userRole.setCreatedAt(LocalDateTime.now());
                sysUserRoleMapper.insert(userRole);
            }
        }
        return true;
    }

    @Override
    public void recordLogin(Long userId, String ip) {
        SysUser update = new SysUser();
        update.setId(userId);
        update.setLastLoginTime(LocalDateTime.now());
        update.setUpdatedAt(LocalDateTime.now());
        updateById(update);
        log.info("用户登录记录, userId={}, ip={}", userId, ip);
    }
}
