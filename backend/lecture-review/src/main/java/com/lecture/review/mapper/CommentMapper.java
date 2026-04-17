package com.lecture.review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lecture.review.entity.Comment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 评论Mapper
 */
@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
}
