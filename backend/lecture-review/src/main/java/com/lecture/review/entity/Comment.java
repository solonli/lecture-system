package com.lecture.review.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 评论/留言实体
 */
@Data
@TableName("comment")
public class Comment implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long lectureId;

    private Long userId;

    /**
     * 父评论ID(NULL为顶级评论)
     */
    private Long parentId;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 状态: NORMAL/HIDDEN/DELETED
     */
    private String status;

    /**
     * 点赞数
     */
    private Integer likeCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
