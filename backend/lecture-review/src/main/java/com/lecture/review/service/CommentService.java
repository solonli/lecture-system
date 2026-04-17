package com.lecture.review.service;

import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.review.entity.Comment;

/**
 * 评论服务接口
 */
public interface CommentService {

    /**
     * 创建评论
     */
    Comment createComment(Comment comment);

    /**
     * 回复评论
     */
    Comment replyComment(Long parentCommentId, Comment reply);

    /**
     * 删除评论
     */
    void deleteComment(Long commentId);

    /**
     * 获取评论列表
     */
    PageResult<Comment> getCommentList(Long lectureId, PageQueryDTO query);

    /**
     * 点赞
     */
    void likeComment(Long commentId, Long userId);

    /**
     * 取消点赞
     */
    void unlikeComment(Long commentId, Long userId);

    /**
     * 隐藏评论
     */
    void hideComment(Long commentId);

    /**
     * 禁言用户
     */
    void banUser(Long userId);
}
