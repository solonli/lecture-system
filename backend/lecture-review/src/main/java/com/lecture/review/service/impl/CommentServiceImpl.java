package com.lecture.review.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.exception.BusinessException;
import com.lecture.common.result.PageResult;
import com.lecture.review.entity.Comment;
import com.lecture.review.entity.CommentLike;
import com.lecture.review.mapper.CommentLikeMapper;
import com.lecture.review.mapper.CommentMapper;
import com.lecture.review.service.CommentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 评论服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final CommentLikeMapper commentLikeMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Comment createComment(Comment comment) {
        comment.setStatus("NORMAL");
        comment.setLikeCount(0);
        comment.setCreatedAt(LocalDateTime.now());
        comment.setUpdatedAt(LocalDateTime.now());

        commentMapper.insert(comment);
        log.info("用户 {} 对讲座 {} 创建评论成功", comment.getUserId(), comment.getLectureId());
        return comment;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Comment replyComment(Long parentCommentId, Comment reply) {
        Comment parentComment = commentMapper.selectById(parentCommentId);
        if (parentComment == null) {
            throw new BusinessException("父评论不存在");
        }

        reply.setParentId(parentCommentId);
        reply.setLectureId(parentComment.getLectureId());
        return createComment(reply);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long commentId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }

        // 软删除
        comment.setStatus("DELETED");
        comment.setUpdatedAt(LocalDateTime.now());
        commentMapper.updateById(comment);

        // 删除关联的点赞记录
        LambdaQueryWrapper<CommentLike> likeWrapper = new LambdaQueryWrapper<>();
        likeWrapper.eq(CommentLike::getCommentId, commentId);
        commentLikeMapper.delete(likeWrapper);

        log.info("评论 {} 已删除", commentId);
    }

    @Override
    public PageResult<Comment> getCommentList(Long lectureId, PageQueryDTO query) {
        Page<Comment> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getLectureId, lectureId)
                .eq(Comment::getStatus, "NORMAL")
                .orderByDesc(Comment::getLikeCount)
                .orderByDesc(Comment::getCreatedAt);

        Page<Comment> result = commentMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), query.getSize(), query.getPage());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void likeComment(Long commentId, Long userId) {
        // 检查是否已点赞
        LambdaQueryWrapper<CommentLike> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(CommentLike::getCommentId, commentId)
                .eq(CommentLike::getUserId, userId);
        if (commentLikeMapper.selectCount(existWrapper) > 0) {
            return;
        }

        // 创建点赞记录
        CommentLike like = new CommentLike();
        like.setCommentId(commentId);
        like.setUserId(userId);
        like.setCreatedAt(LocalDateTime.now());
        commentLikeMapper.insert(like);

        // 更新评论点赞数
        Comment comment = commentMapper.selectById(commentId);
        if (comment != null) {
            comment.setLikeCount(comment.getLikeCount() + 1);
            comment.setUpdatedAt(LocalDateTime.now());
            commentMapper.updateById(comment);
        }

        log.info("用户 {} 点赞评论 {}", userId, commentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlikeComment(Long commentId, Long userId) {
        // 删除点赞记录
        LambdaQueryWrapper<CommentLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommentLike::getCommentId, commentId)
                .eq(CommentLike::getUserId, userId);
        int deleted = commentLikeMapper.delete(wrapper);

        if (deleted > 0) {
            // 更新评论点赞数
            Comment comment = commentMapper.selectById(commentId);
            if (comment != null && comment.getLikeCount() > 0) {
                comment.setLikeCount(comment.getLikeCount() - 1);
                comment.setUpdatedAt(LocalDateTime.now());
                commentMapper.updateById(comment);
            }
        }

        log.info("用户 {} 取消点赞评论 {}", userId, commentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void hideComment(Long commentId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }

        comment.setStatus("HIDDEN");
        comment.setUpdatedAt(LocalDateTime.now());
        commentMapper.updateById(comment);
        log.info("评论 {} 已隐藏", commentId);
    }

    @Override
    public void banUser(Long userId) {
        log.info("用户 {} 已被禁言", userId);
        // 禁言逻辑可扩展，如记录到禁言表等
        // 当前为框架实现
    }
}
