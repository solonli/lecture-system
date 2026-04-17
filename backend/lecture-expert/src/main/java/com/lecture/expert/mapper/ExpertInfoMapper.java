package com.lecture.expert.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lecture.expert.entity.ExpertInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 专家信息Mapper
 */
@Mapper
public interface ExpertInfoMapper extends BaseMapper<ExpertInfo> {
}
