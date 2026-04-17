package com.lecture.lecture.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lecture.lecture.entity.LectureInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 讲座信息Mapper
 */
@Mapper
public interface LectureInfoMapper extends BaseMapper<LectureInfo> {
}
