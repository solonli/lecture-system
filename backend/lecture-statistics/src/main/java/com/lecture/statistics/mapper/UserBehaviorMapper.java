package com.lecture.statistics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lecture.statistics.entity.UserBehavior;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 用户行为Mapper
 */
@Mapper
public interface UserBehaviorMapper extends BaseMapper<UserBehavior> {

    /**
     * 获取用户学习档案
     */
    Map<String, Object> getUserLearningProfile(@Param("userId") Long userId);

    /**
     * 获取学生活跃度排行
     */
    List<Map<String, Object>> getStudentActivityRanking(@Param("limit") Integer limit);
}
