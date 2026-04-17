package com.lecture.review.service;

import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.review.entity.Review;

import java.util.Map;

/**
 * 评价服务接口
 */
public interface ReviewService {

    /**
     * 创建评价
     */
    Review createReview(Long lectureId, Long userId, Review review);

    /**
     * 更新评价
     */
    void updateReview(Long reviewId, Long userId, Review review);

    /**
     * 删除评价
     */
    void deleteReview(Long reviewId);

    /**
     * 获取评价列表
     */
    PageResult<Review> getReviewList(Long lectureId, PageQueryDTO query);

    /**
     * 获取评价统计
     */
    Map<String, Object> getReviewStats(Long lectureId);

    /**
     * 隐藏评价
     */
    void hideReview(Long reviewId);

    /**
     * 获取用户评价列表
     */
    PageResult<Review> getUserReviews(Long userId, PageQueryDTO query);
}
