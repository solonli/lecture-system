package com.lecture.review.controller;

import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.common.result.R;
import com.lecture.review.dto.CommentDTO;
import com.lecture.review.entity.Comment;
import com.lecture.review.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 评论管理控制器
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    /**
     * 创建评论
     */
    @PostMapping("/lectures/{lectureId}/comments")
    public R<Comment> createComment(@PathVariable Long lectureId,
                                    @RequestHeader("X-User-Id") Long userId,
                                    @RequestBody @Valid CommentDTO dto) {
        Comment comment = new Comment();
        comment.setLectureId(lectureId);
        comment.setUserId(userId);
        comment.setContent(dto.getContent());
        return R.ok(commentService.createComment(comment));
    }

    /**
     * 回复评论
     */
    @PostMapping("/comments/{id}/reply")
    public R<Comment> replyComment(@PathVariable Long id,
                                   @RequestHeader("X-User-Id") Long userId,
                                   @RequestBody @Valid CommentDTO dto) {
        Comment reply = new Comment();
        reply.setUserId(userId);
        reply.setContent(dto.getContent());
        return R.ok(commentService.replyComment(id, reply));
    }

    /**
     * 删除评论
     */
    @DeleteMapping("/comments/{id}")
    public R<Void> deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
        return R.ok();
    }

    /**
     * 获取评论列表
     */
    @GetMapping("/lectures/{lectureId}/comments")
    public R<PageResult<Comment>> getCommentList(@PathVariable Long lectureId,
                                                  @Valid PageQueryDTO query) {
        return R.ok(commentService.getCommentList(lectureId, query));
    }

    /**
     * 点赞
     */
    @PostMapping("/comments/{id}/like")
    public R<Void> likeComment(@PathVariable Long id,
                               @RequestHeader("X-User-Id") Long userId) {
        commentService.likeComment(id, userId);
        return R.ok();
    }

    /**
     * 取消点赞
     */
    @DeleteMapping("/comments/{id}/like")
    public R<Void> unlikeComment(@PathVariable Long id,
                                 @RequestHeader("X-User-Id") Long userId) {
        commentService.unlikeComment(id, userId);
        return R.ok();
    }

    /**
     * 隐藏评论
     */
    @PutMapping("/comments/{id}/hide")
    public R<Void> hideComment(@PathVariable Long id) {
        commentService.hideComment(id);
        return R.ok();
    }
}
