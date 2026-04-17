package com.lecture.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lecture.user.entity.SysPermission;
import org.apache.ibatis.annotations.Mapper;

/**
 * 权限Mapper
 */
@Mapper
public interface SysPermissionMapper extends BaseMapper<SysPermission> {
}
