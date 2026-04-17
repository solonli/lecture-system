package com.lecture.lecture.dto;

import lombok.Data;

/**
 * 讲座查询DTO
 */
@Data
public class LectureQueryDTO {

    /** 讲座状态 */
    private String status;

    /** 讲座分类 */
    private String category;

    /** 讲座类型 */
    private String type;

    /** 专家ID */
    private Long expertId;

    /** 发布人ID */
    private Long publisherId;

    /** 关键词搜索 */
    private String keyword;

    /** 当前页码 */
    private Integer page = 1;

    /** 每页大小 */
    private Integer size = 10;

    /** 排序字段 */
    private String sortBy;

    /** 排序方向 */
    private String sortDirection = "desc";
}
