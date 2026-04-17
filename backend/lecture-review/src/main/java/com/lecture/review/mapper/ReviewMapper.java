package com.lecture.review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lecture.review.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 评价Mapper
 */
@Mapper
public interface ReviewMapper extends BaseMapper<Review> {

    /**
     * 获取评价统计
     */
    Map<String, Object> getReviewStats(@Param("lectureId") Long lectureId);
}
