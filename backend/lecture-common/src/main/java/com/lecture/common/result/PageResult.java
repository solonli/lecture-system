package com.lecture.common.result;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页结果
 *
 * @param <T> 数据类型
 */
@Data
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 数据列表
     */
    private List<T> content;

    /**
     * 总记录数
     */
    private long totalElements;

    /**
     * 总页数
     */
    private int totalPages;

    /**
     * 每页大小
     */
    private int size;

    /**
     * 当前页码（从0开始）
     */
    private int number;

    public PageResult() {
    }

    public PageResult(List<T> content, long totalElements, int totalPages, int size, int number) {
        this.content = content;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
        this.size = size;
        this.number = number;
    }

    /**
     * 构建分页结果
     *
     * @param content        数据列表
     * @param totalElements  总记录数
     * @param size           每页大小
     * @param number         当前页码
     * @param <T>            数据类型
     * @return 分页结果
     */
    public static <T> PageResult<T> of(List<T> content, long totalElements, int size, int number) {
        int totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 0;
        return new PageResult<>(content, totalElements, totalPages, size, number);
    }

    /**
     * 空分页结果
     */
    public static <T> PageResult<T> empty(int size, int number) {
        return new PageResult<>(List.of(), 0, 0, size, number);
    }
}
