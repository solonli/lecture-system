package com.lecture.review.controller;

import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.common.result.R;
import com.lecture.review.dto.ReviewDTO;
import com.lecture.review.entity.Review;
import com.lecture.review.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 评价管理控制器
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    /**
     * 提交评价
     */
    @PostMapping("/lectures/{lectureId}/reviews")
    public R<Review> createReview(@PathVariable Long lectureId,
                                  @RequestHeader("X-User-Id") Long userId,
                                  @RequestBody @Valid ReviewDTO dto) {
        Review review = new Review();
        review.setRating(dto.getRating());
        review.setContent(dto.getContent());
        review.setIsAnonymous(dto.getIsAnonymous());
        return R.ok(reviewService.createReview(lectureId, userId, review));
    }

    /**
     * 更新评价
     */
    @PutMapping("/reviews/{id}")
    public R<Void> updateReview(@PathVariable Long id,
                                @RequestHeader("X-User-Id") Long userId,
                                @RequestBody @Valid ReviewDTO dto) {
        Review review = new Review();
        review.setRating(dto.getRating());
        review.setContent(dto.getContent());
        review.setIsAnonymous(dto.getIsAnonymous());
        reviewService.updateReview(id, userId, review);
        return R.ok();
    }

    /**
     * 删除评价
     */
    @DeleteMapping("/reviews/{id}")
    public R<Void> deleteReview(@PathVariable Long id) {
        reviewService.deleteReview(id);
        return R.ok();
    }

    /**
     * 获取评价列表
     */
    @GetMapping("/lectures/{lectureId}/reviews")
    public R<PageResult<Review>> getReviewList(@PathVariable Long lectureId,
                                                @Valid PageQueryDTO query) {
        return R.ok(reviewService.getReviewList(lectureId, query));
    }

    /**
     * 获取评价统计
     */
    @GetMapping("/lectures/{lectureId}/review-stats")
    public R<Map<String, Object>> getReviewStats(@PathVariable Long lectureId) {
        return R.ok(reviewService.getReviewStats(lectureId));
    }

    /**
     * 隐藏评价
     */
    @PutMapping("/reviews/{id}/hide")
    public R<Void> hideReview(@PathVariable Long id) {
        reviewService.hideReview(id);
        return R.ok();
    }

    /**
     * 获取用户评价列表
     */
    @GetMapping("/users/{userId}/reviews")
    public R<PageResult<Review>> getUserReviews(@PathVariable Long userId,
                                                 @Valid PageQueryDTO query) {
        return R.ok(reviewService.getUserReviews(userId, query));
    }
}
