package com.lecture.review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lecture.review.entity.CommentLike;
import org.apache.ibatis.annotations.Mapper;

/**
 * 评论点赞Mapper
 */
@Mapper
public interface CommentLikeMapper extends BaseMapper<CommentLike> {
}
