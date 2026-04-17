package com.lecture.statistics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lecture.statistics.entity.LectureStatistics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 讲座统计Mapper
 */
@Mapper
public interface LectureStatisticsMapper extends BaseMapper<LectureStatistics> {

    /**
     * 获取总览统计
     */
    Map<String, Object> getOverviewStatistics();

    /**
     * 获取讲座排行
     */
    List<Map<String, Object>> getLectureRanking(@Param("sortBy") String sortBy, @Param("limit") Integer limit);

    /**
     * 获取专家排行
     */
    List<Map<String, Object>> getExpertRanking(@Param("limit") Integer limit);

    /**
     * 获取分类分布
     */
    List<Map<String, Object>> getCategoryDistribution();

    /**
     * 获取趋势数据
     */
    List<Map<String, Object>> getTrendData(@Param("period") String period);

    /**
     * 按日期范围获取统计
     */
    Map<String, Object> getStatisticsByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);
}
