package com.lecture.common.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 分页查询DTO
 */
@Data
public class PageQueryDTO {

    /**
     * 当前页码（从1开始）
     */
    @Min(value = 1, message = "页码不能小于1")
    private Integer page = 1;

    /**
     * 每页大小
     */
    @Min(value = 1, message = "每页大小不能小于1")
    @Max(value = 100, message = "每页大小不能超过100")
    private Integer size = 10;

    /**
     * 排序字段
     */
    private String sortBy;

    /**
     * 排序方向: asc/desc
     */
    private String sortDirection = "desc";

    /**
     * 关键词搜索
     */
    private String keyword;

    /**
     * 获取MyBatis-Plus分页偏移量
     */
    public long getOffset() {
        return (long) (page - 1) * size;
    }
}
