package com.lecture.lecture.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.lecture.entity.LectureInfo;

import java.util.List;

/**
 * 讲座服务接口
 */
public interface LectureService {

    /**
     * 创建讲座
     */
    LectureInfo createLecture(LectureInfo lecture);

    /**
     * 更新讲座
     */
    LectureInfo updateLecture(LectureInfo lecture);

    /**
     * 删除讲座
     */
    void deleteLecture(Long id);

    /**
     * 获取讲座详情
     */
    LectureInfo getLectureById(Long id);

    /**
     * 分页查询讲座列表
     */
    PageResult<LectureInfo> getLectureList(PageQueryDTO query, String status, String category, String keyword);

    /**
     * 发布讲座
     */
    void publishLecture(Long id);

    /**
     * 取消讲座
     */
    void cancelLecture(Long id);

    /**
     * 批量更新状态
     */
    void batchUpdateStatus(List<Long> ids, String status);

    /**
     * 获取讲座日历数据
     */
    List<LectureInfo> getLectureCalendar(String startDate, String endDate);

    /**
     * 获取即将开始的讲座
     */
    List<LectureInfo> getUpcomingLectures();

    /**
     * 获取热门讲座
     */
    List<LectureInfo> getHotLectures();

    /**
     * 获取推荐讲座（基于标签和浏览历史）
     */
    List<LectureInfo> getRecommendedLectures(Long userId);

    /**
     * 增加浏览量
     */
    void incrementViewCount(Long lectureId);

    /**
     * 更新报名人数
     */
    void updateEnrolledCount(Long lectureId);

    /**
     * 更新签到人数
     */
    void updateSignInCount(Long lectureId);
}
