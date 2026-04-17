package com.lecture.expert.controller;

import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.common.result.R;
import com.lecture.expert.dto.ExpertCreateDTO;
import com.lecture.expert.dto.ExpertImportDTO;
import com.lecture.expert.dto.ExpertUpdateDTO;
import com.lecture.expert.entity.ExpertInfo;
import com.lecture.expert.entity.ExpertTag;
import com.lecture.expert.service.ExpertService;
import com.lecture.expert.service.ExpertTagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 专家管理控制器
 */
@RestController
@RequestMapping("/api/v1/experts")
@RequiredArgsConstructor
public class ExpertController {

    private final ExpertService expertService;
    private final ExpertTagService expertTagService;

    /**
     * 获取专家列表(分页)
     */
    @GetMapping
    public R<PageResult<ExpertInfo>> getExpertList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDirection,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String field) {

        PageQueryDTO query = new PageQueryDTO();
        query.setPage(page);
        query.setSize(size);
        query.setSortBy(sortBy);
        query.setSortDirection(sortDirection);

        PageResult<ExpertInfo> result = expertService.getExpertList(query, keyword, field);
        return R.ok(result);
    }

    /**
     * 获取专家详情
     */
    @GetMapping("/{id}")
    public R<ExpertInfo> getExpertById(@PathVariable Long id) {
        ExpertInfo expert = expertService.getExpertById(id);
        return R.ok(expert);
    }

    /**
     * 创建专家
     */
    @PostMapping
    public R<ExpertInfo> createExpert(@Valid @RequestBody ExpertCreateDTO dto) {
        ExpertInfo expert = new ExpertInfo();
        BeanUtils.copyProperties(dto, expert);
        ExpertInfo result = expertService.createExpert(expert);
        return R.ok(result);
    }

    /**
     * 更新专家信息
     */
    @PutMapping("/{id}")
    public R<ExpertInfo> updateExpert(@PathVariable Long id, @Valid @RequestBody ExpertUpdateDTO dto) {
        ExpertInfo expert = new ExpertInfo();
        BeanUtils.copyProperties(dto, expert);
        expert.setId(id);
        ExpertInfo result = expertService.updateExpert(expert);
        return R.ok(result);
    }

    /**
     * 删除专家
     */
    @DeleteMapping("/{id}")
    public R<Void> deleteExpert(@PathVariable Long id) {
        expertService.deleteExpert(id);
        return R.ok();
    }

    /**
     * 批量导入专家
     */
    @PostMapping("/batch-import")
    public R<Integer> batchImportExperts(@Valid @RequestBody List<ExpertImportDTO> dtoList) {
        List<ExpertInfo> experts = dtoList.stream().map(dto -> {
            ExpertInfo expert = new ExpertInfo();
            BeanUtils.copyProperties(dto, expert);
            return expert;
        }).toList();

        int count = expertService.batchImportExperts(experts);
        return R.ok("批量导入成功", count);
    }

    /**
     * 批量导出专家
     */
    @GetMapping("/batch-export")
    public R<List<ExpertInfo>> batchExportExperts() {
        List<ExpertInfo> result = expertService.batchExportExperts();
        return R.ok(result);
    }

    /**
     * 更新专家状态
     */
    @PutMapping("/{id}/status")
    public R<Void> updateExpertStatus(@PathVariable Long id,
                                       @RequestBody Map<String, String> params) {
        String status = params.get("status");
        expertService.updateExpertStatus(id, status);
        return R.ok();
    }

    /**
     * 更新预约状态
     */
    @PutMapping("/{id}/booking-status")
    public R<Void> updateBookingStatus(@PathVariable Long id,
                                        @RequestBody Map<String, String> params) {
        String bookingStatus = params.get("bookingStatus");
        expertService.updateBookingStatus(id, bookingStatus);
        return R.ok();
    }

    /**
     * 获取专家讲座列表
     */
    @GetMapping("/{id}/lectures")
    public R<List<Object>> getExpertLectures(@PathVariable Long id) {
        List<Object> result = expertService.getExpertLectures(id);
        return R.ok(result);
    }

    /**
     * 获取专家评分
     */
    @GetMapping("/{id}/rating")
    public R<Object> getExpertRating(@PathVariable Long id) {
        Object result = expertService.getExpertRating(id);
        return R.ok(result);
    }

    /**
     * 搜索专家
     */
    @GetMapping("/search")
    public R<List<ExpertInfo>> searchExperts(@RequestParam String keyword) {
        List<ExpertInfo> result = expertService.searchExperts(keyword);
        return R.ok(result);
    }

    /**
     * 获取专家标签
     */
    @GetMapping("/{id}/tags")
    public R<List<ExpertTag>> getTags(@PathVariable Long id) {
        List<ExpertTag> result = expertTagService.getTagsByExpertId(id);
        return R.ok(result);
    }

    /**
     * 添加标签
     */
    @PostMapping("/{id}/tags")
    public R<ExpertTag> addTag(@PathVariable Long id,
                                @RequestBody Map<String, String> params) {
        String tagName = params.get("tagName");
        ExpertTag result = expertTagService.addTag(id, tagName);
        return R.ok(result);
    }

    /**
     * 更新标签
     */
    @PutMapping("/tags/{tagId}")
    public R<ExpertTag> updateTag(@PathVariable Long tagId,
                                   @RequestBody Map<String, String> params) {
        String tagName = params.get("tagName");
        ExpertTag result = expertTagService.updateTag(tagId, tagName);
        return R.ok(result);
    }

    /**
     * 删除标签
     */
    @DeleteMapping("/tags/{tagId}")
    public R<Void> removeTag(@PathVariable Long tagId) {
        expertTagService.removeTag(tagId);
        return R.ok();
    }
}
