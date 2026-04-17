package com.lecture.statistics.controller;

import com.lecture.common.result.R;
import com.lecture.statistics.entity.LectureStatistics;
import com.lecture.statistics.service.LectureStatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 数据统计控制器
 */
@RestController
@RequestMapping("/api/v1/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final LectureStatisticsService lectureStatisticsService;

    /**
     * 获取总览统计
     */
    @GetMapping("/overview")
    public R<Map<String, Object>> getOverviewStatistics() {
        return R.ok(lectureStatisticsService.getOverviewStatistics());
    }

    /**
     * 获取讲座统计
     */
    @GetMapping("/lectures/{lectureId}")
    public R<LectureStatistics> getLectureStatistics(@PathVariable Long lectureId) {
        return R.ok(lectureStatisticsService.getLectureStatistics(lectureId));
    }

    /**
     * 获取讲座排行
     */
    @GetMapping("/lecture-ranking")
    public R<List<Map<String, Object>>> getLectureRanking(
            @RequestParam(defaultValue = "viewCount") String sortBy,
            @RequestParam(defaultValue = "10") Integer limit) {
        return R.ok(lectureStatisticsService.getLectureRanking(sortBy, limit));
    }

    /**
     * 获取专家排行
     */
    @GetMapping("/expert-ranking")
    public R<List<Map<String, Object>>> getExpertRanking(
            @RequestParam(defaultValue = "10") Integer limit) {
        return R.ok(lectureStatisticsService.getExpertRanking(limit));
    }

    /**
     * 获取学生活跃度排行
     */
    @GetMapping("/student-ranking")
    public R<List<Map<String, Object>>> getStudentActivityRanking(
            @RequestParam(defaultValue = "10") Integer limit) {
        return R.ok(lectureStatisticsService.getStudentActivityRanking(limit));
    }

    /**
     * 按日期范围获取统计
     */
    @GetMapping("/date-range")
    public R<Map<String, Object>> getStatisticsByDateRange(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return R.ok(lectureStatisticsService.getStatisticsByDateRange(startDate, endDate));
    }

    /**
     * 获取分类分布
     */
    @GetMapping("/category-distribution")
    public R<List<Map<String, Object>>> getCategoryDistribution() {
        return R.ok(lectureStatisticsService.getCategoryDistribution());
    }

    /**
     * 获取趋势数据
     */
    @GetMapping("/trend")
    public R<List<Map<String, Object>>> getTrendData(
            @RequestParam(defaultValue = "day") String period) {
        return R.ok(lectureStatisticsService.getTrendData(period));
    }

    /**
     * 导出统计报表
     */
    @GetMapping("/export")
    public R<Map<String, Object>> exportStatistics() {
        Map<String, Object> exportData = new java.util.HashMap<>();
        exportData.put("overview", lectureStatisticsService.getOverviewStatistics());
        exportData.put("categoryDistribution", lectureStatisticsService.getCategoryDistribution());
        exportData.put("lectureRanking", lectureStatisticsService.getLectureRanking("viewCount", 10));
        exportData.put("expertRanking", lectureStatisticsService.getExpertRanking(10));
        return R.ok(exportData);
    }
}
