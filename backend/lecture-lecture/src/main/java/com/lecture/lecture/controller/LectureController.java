package com.lecture.lecture.controller;

import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.common.result.R;
import com.lecture.lecture.dto.LectureCreateDTO;
import com.lecture.lecture.dto.LectureUpdateDTO;
import com.lecture.lecture.dto.MaterialUploadDTO;
import com.lecture.lecture.entity.LectureInfo;
import com.lecture.lecture.entity.LectureMaterial;
import com.lecture.lecture.entity.LectureTag;
import com.lecture.lecture.service.LectureMaterialService;
import com.lecture.lecture.service.LectureService;
import com.lecture.lecture.service.LectureTagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 讲座管理控制器
 */
@RestController
@RequestMapping("/api/v1/lectures")
@RequiredArgsConstructor
public class LectureController {

    private final LectureService lectureService;
    private final LectureMaterialService lectureMaterialService;
    private final LectureTagService lectureTagService;

    /**
     * 获取讲座列表(分页,支持筛选)
     */
    @GetMapping
    public R<PageResult<LectureInfo>> getLectureList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDirection,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword) {

        PageQueryDTO query = new PageQueryDTO();
        query.setPage(page);
        query.setSize(size);
        query.setSortBy(sortBy);
        query.setSortDirection(sortDirection);

        PageResult<LectureInfo> result = lectureService.getLectureList(query, status, category, keyword);
        return R.ok(result);
    }

    /**
     * 获取讲座详情
     */
    @GetMapping("/{id}")
    public R<LectureInfo> getLectureById(@PathVariable Long id) {
        LectureInfo lecture = lectureService.getLectureById(id);
        return R.ok(lecture);
    }

    /**
     * 创建讲座
     */
    @PostMapping
    public R<LectureInfo> createLecture(@Valid @RequestBody LectureCreateDTO dto) {
        LectureInfo lecture = new LectureInfo();
        BeanUtils.copyProperties(dto, lecture);
        LectureInfo result = lectureService.createLecture(lecture);
        return R.ok(result);
    }

    /**
     * 更新讲座
     */
    @PutMapping("/{id}")
    public R<LectureInfo> updateLecture(@PathVariable Long id, @Valid @RequestBody LectureUpdateDTO dto) {
        LectureInfo lecture = new LectureInfo();
        BeanUtils.copyProperties(dto, lecture);
        lecture.setId(id);
        LectureInfo result = lectureService.updateLecture(lecture);
        return R.ok(result);
    }

    /**
     * 删除讲座
     */
    @DeleteMapping("/{id}")
    public R<Void> deleteLecture(@PathVariable Long id) {
        lectureService.deleteLecture(id);
        return R.ok();
    }

    /**
     * 发布讲座
     */
    @PutMapping("/{id}/publish")
    public R<Void> publishLecture(@PathVariable Long id) {
        lectureService.publishLecture(id);
        return R.ok();
    }

    /**
     * 取消讲座
     */
    @PutMapping("/{id}/cancel")
    public R<Void> cancelLecture(@PathVariable Long id) {
        lectureService.cancelLecture(id);
        return R.ok();
    }

    /**
     * 批量更新状态
     */
    @PostMapping("/batch-status")
    public R<Void> batchUpdateStatus(@RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) params.get("ids");
        String status = (String) params.get("status");
        lectureService.batchUpdateStatus(ids, status);
        return R.ok();
    }

    /**
     * 获取讲座日历
     */
    @GetMapping("/calendar")
    public R<List<LectureInfo>> getLectureCalendar(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        List<LectureInfo> result = lectureService.getLectureCalendar(startDate, endDate);
        return R.ok(result);
    }

    /**
     * 获取即将开始的讲座
     */
    @GetMapping("/upcoming")
    public R<List<LectureInfo>> getUpcomingLectures() {
        List<LectureInfo> result = lectureService.getUpcomingLectures();
        return R.ok(result);
    }

    /**
     * 获取热门讲座
     */
    @GetMapping("/hot")
    public R<List<LectureInfo>> getHotLectures() {
        List<LectureInfo> result = lectureService.getHotLectures();
        return R.ok(result);
    }

    /**
     * 获取推荐讲座
     */
    @GetMapping("/recommended")
    public R<List<LectureInfo>> getRecommendedLectures(
            @RequestParam(required = false) Long userId) {
        List<LectureInfo> result = lectureService.getRecommendedLectures(userId);
        return R.ok(result);
    }

    /**
     * 增加浏览量
     */
    @PostMapping("/{id}/view")
    public R<Void> incrementViewCount(@PathVariable Long id) {
        lectureService.incrementViewCount(id);
        return R.ok();
    }

    /**
     * 获取讲座资料
     */
    @GetMapping("/{id}/materials")
    public R<List<LectureMaterial>> getMaterials(@PathVariable Long id) {
        List<LectureMaterial> result = lectureMaterialService.getMaterialsByLectureId(id);
        return R.ok(result);
    }

    /**
     * 上传讲座资料
     */
    @PostMapping("/{id}/materials")
    public R<LectureMaterial> uploadMaterial(@PathVariable Long id,
                                              @Valid @RequestBody MaterialUploadDTO dto) {
        dto.setLectureId(id);
        LectureMaterial material = new LectureMaterial();
        BeanUtils.copyProperties(dto, material);
        LectureMaterial result = lectureMaterialService.uploadMaterial(material);
        return R.ok(result);
    }

    /**
     * 删除资料
     */
    @DeleteMapping("/materials/{materialId}")
    public R<Void> deleteMaterial(@PathVariable Long materialId) {
        lectureMaterialService.deleteMaterial(materialId);
        return R.ok();
    }

    /**
     * 获取讲座标签
     */
    @GetMapping("/{id}/tags")
    public R<List<LectureTag>> getTags(@PathVariable Long id) {
        List<LectureTag> result = lectureTagService.getTagsByLectureId(id);
        return R.ok(result);
    }

    /**
     * 添加标签
     */
    @PostMapping("/{id}/tags")
    public R<LectureTag> addTag(@PathVariable Long id,
                                 @RequestBody Map<String, String> params) {
        String tagName = params.get("tagName");
        LectureTag result = lectureTagService.addTag(id, tagName);
        return R.ok(result);
    }

    /**
     * 删除标签
     */
    @DeleteMapping("/tags/{tagId}")
    public R<Void> removeTag(@PathVariable Long tagId) {
        lectureTagService.removeTag(tagId);
        return R.ok();
    }
}
