package com.lecture.review.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.exception.BusinessException;
import com.lecture.common.result.PageResult;
import com.lecture.review.entity.Review;
import com.lecture.review.mapper.ReviewMapper;
import com.lecture.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 评价服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewMapper reviewMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Review createReview(Long lectureId, Long userId, Review review) {
        // 检查是否已评价
        LambdaQueryWrapper<Review> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(Review::getLectureId, lectureId)
                .eq(Review::getUserId, userId)
                .ne(Review::getStatus, "DELETED");
        Review existReview = reviewMapper.selectOne(existWrapper);
        if (existReview != null) {
            throw new BusinessException(BusinessException.ErrorCode.REVIEW_ALREADY_EXISTS);
        }

        review.setLectureId(lectureId);
        review.setUserId(userId);
        review.setStatus("NORMAL");
        review.setCreatedAt(LocalDateTime.now());
        review.setUpdatedAt(LocalDateTime.now());

        if (review.getIsAnonymous() == null) {
            review.setIsAnonymous(false);
        }

        reviewMapper.insert(review);
        log.info("用户 {} 对讲座 {} 创建评价成功", userId, lectureId);
        return review;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateReview(Long reviewId, Long userId, Review review) {
        Review existReview = reviewMapper.selectById(reviewId);
        if (existReview == null) {
            throw new BusinessException(BusinessException.ErrorCode.REVIEW_NOT_FOUND);
        }
        if (!existReview.getUserId().equals(userId)) {
            throw new BusinessException(BusinessException.ErrorCode.FORBIDDEN);
        }

        // 更新允许修改的字段
        if (review.getRating() != null) {
            existReview.setRating(review.getRating());
        }
        if (review.getContent() != null) {
            existReview.setContent(review.getContent());
        }
        if (review.getIsAnonymous() != null) {
            existReview.setIsAnonymous(review.getIsAnonymous());
        }
        existReview.setUpdatedAt(LocalDateTime.now());

        reviewMapper.updateById(existReview);
        log.info("评价 {} 更新成功", reviewId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReview(Long reviewId) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BusinessException(BusinessException.ErrorCode.REVIEW_NOT_FOUND);
        }

        review.setStatus("DELETED");
        review.setUpdatedAt(LocalDateTime.now());
        reviewMapper.updateById(review);
        log.info("评价 {} 已删除", reviewId);
    }

    @Override
    public PageResult<Review> getReviewList(Long lectureId, PageQueryDTO query) {
        Page<Review> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getLectureId, lectureId)
                .eq(Review::getStatus, "NORMAL")
                .orderByDesc(Review::getCreatedAt);

        Page<Review> result = reviewMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), query.getSize(), query.getPage());
    }

    @Override
    public Map<String, Object> getReviewStats(Long lectureId) {
        return reviewMapper.getReviewStats(lectureId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void hideReview(Long reviewId) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw new BusinessException(BusinessException.ErrorCode.REVIEW_NOT_FOUND);
        }

        review.setStatus("HIDDEN");
        review.setUpdatedAt(LocalDateTime.now());
        reviewMapper.updateById(review);
        log.info("评价 {} 已隐藏", reviewId);
    }

    @Override
    public PageResult<Review> getUserReviews(Long userId, PageQueryDTO query) {
        Page<Review> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getUserId, userId)
                .ne(Review::getStatus, "DELETED")
                .orderByDesc(Review::getCreatedAt);

        Page<Review> result = reviewMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), query.getSize(), query.getPage());
    }
}
