package com.lecture.statistics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lecture.common.exception.BusinessException;
import com.lecture.statistics.entity.LectureStatistics;
import com.lecture.statistics.mapper.LectureStatisticsMapper;
import com.lecture.statistics.mapper.UserBehaviorMapper;
import com.lecture.statistics.service.LectureStatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 讲座统计服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LectureStatisticsServiceImpl implements LectureStatisticsService {

    private final LectureStatisticsMapper lectureStatisticsMapper;
    private final UserBehaviorMapper userBehaviorMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatistics(Long lectureId) {
        LambdaQueryWrapper<LectureStatistics> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LectureStatistics::getLectureId, lectureId);
        LectureStatistics statistics = lectureStatisticsMapper.selectOne(wrapper);

        if (statistics == null) {
            statistics = new LectureStatistics();
            statistics.setLectureId(lectureId);
            statistics.setViewCount(0);
            statistics.setEnrollCount(0);
            statistics.setSignInCount(0);
            statistics.setCompleteCount(0);
            statistics.setCreatedAt(LocalDateTime.now());
            statistics.setUpdatedAt(LocalDateTime.now());
            lectureStatisticsMapper.insert(statistics);
        } else {
            statistics.setUpdatedAt(LocalDateTime.now());
            lectureStatisticsMapper.updateById(statistics);
        }

        log.info("更新讲座 {} 统计数据", lectureId);
    }

    @Override
    public LectureStatistics getLectureStatistics(Long lectureId) {
        LambdaQueryWrapper<LectureStatistics> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LectureStatistics::getLectureId, lectureId);
        LectureStatistics statistics = lectureStatisticsMapper.selectOne(wrapper);

        if (statistics == null) {
            // 返回空统计对象
            statistics = new LectureStatistics();
            statistics.setLectureId(lectureId);
            statistics.setViewCount(0);
            statistics.setEnrollCount(0);
            statistics.setSignInCount(0);
            statistics.setCompleteCount(0);
        }
        return statistics;
    }

    @Override
    public Map<String, Object> getOverviewStatistics() {
        return lectureStatisticsMapper.getOverviewStatistics();
    }

    @Override
    public List<Map<String, Object>> getLectureRanking(String sortBy, Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        if (sortBy == null || sortBy.isEmpty()) {
            sortBy = "viewCount";
        }
        return lectureStatisticsMapper.getLectureRanking(sortBy, limit);
    }

    @Override
    public List<Map<String, Object>> getExpertRanking(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        return lectureStatisticsMapper.getExpertRanking(limit);
    }

    @Override
    public List<Map<String, Object>> getStudentActivityRanking(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        return userBehaviorMapper.getStudentActivityRanking(limit);
    }

    @Override
    public Map<String, Object> getStatisticsByDateRange(String startDate, String endDate) {
        return lectureStatisticsMapper.getStatisticsByDateRange(startDate, endDate);
    }

    @Override
    public List<Map<String, Object>> getCategoryDistribution() {
        return lectureStatisticsMapper.getCategoryDistribution();
    }

    @Override
    public List<Map<String, Object>> getTrendData(String period) {
        if (period == null || period.isEmpty()) {
            period = "day";
        }
        return lectureStatisticsMapper.getTrendData(period);
    }
}
