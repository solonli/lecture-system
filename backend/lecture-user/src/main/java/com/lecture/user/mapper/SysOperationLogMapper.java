package com.lecture.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lecture.user.entity.SysOperationLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 操作日志Mapper
 */
@Mapper
public interface SysOperationLogMapper extends BaseMapper<SysOperationLog> {
}
