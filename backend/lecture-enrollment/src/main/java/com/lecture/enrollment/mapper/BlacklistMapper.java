package com.lecture.enrollment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lecture.enrollment.entity.Blacklist;
import org.apache.ibatis.annotations.Mapper;

/**
 * 黑名单Mapper
 */
@Mapper
public interface BlacklistMapper extends BaseMapper<Blacklist> {
}
