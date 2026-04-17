package com.lecture.expert.dto;

import lombok.Data;

/**
 * 专家查询DTO
 */
@Data
public class ExpertQueryDTO {

    /** 关键词搜索 */
    private String keyword;

    /** 研究领域 */
    private String field;

    /** 状态 */
    private String status;

    /** 预约状态 */
    private String bookingStatus;

    /** 当前页码 */
    private Integer page = 1;

    /** 每页大小 */
    private Integer size = 10;

    /** 排序字段 */
    private String sortBy;

    /** 排序方向 */
    private String sortDirection = "desc";
}
