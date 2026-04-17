package com.lecture.statistics.service;

import com.lecture.statistics.entity.LectureStatistics;

import java.util.List;
import java.util.Map;

/**
 * 讲座统计服务接口
 */
public interface LectureStatisticsService {

    /**
     * 更新讲座统计
     */
    void updateStatistics(Long lectureId);

    /**
     * 获取讲座统计
     */
    LectureStatistics getLectureStatistics(Long lectureId);

    /**
     * 获取总览统计
     */
    Map<String, Object> getOverviewStatistics();

    /**
     * 获取讲座排行
     */
    List<Map<String, Object>> getLectureRanking(String sortBy, Integer limit);

    /**
     * 获取专家排行
     */
    List<Map<String, Object>> getExpertRanking(Integer limit);

    /**
     * 获取学生活跃度排行
     */
    List<Map<String, Object>> getStudentActivityRanking(Integer limit);

    /**
     * 按日期范围获取统计
     */
    Map<String, Object> getStatisticsByDateRange(String startDate, String endDate);

    /**
     * 获取分类分布
     */
    List<Map<String, Object>> getCategoryDistribution();

    /**
     * 获取趋势数据
     */
    List<Map<String, Object>> getTrendData(String period);
}
