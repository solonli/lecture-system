package com.lecture.enrollment.controller;

import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.common.result.R;
import com.lecture.enrollment.dto.BlacklistDTO;
import com.lecture.enrollment.entity.Blacklist;
import com.lecture.enrollment.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 黑名单管理控制器
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class BlacklistController {

    private final EnrollmentService enrollmentService;

    /**
     * 添加黑名单
     */
    @PostMapping("/blacklist")
    public R<Void> addToBlacklist(@RequestBody @Valid BlacklistDTO dto,
                                  @RequestHeader("X-User-Id") Long adminId) {
        enrollmentService.addToBlacklist(dto.getUserId(), dto.getReason(), adminId, dto.getBanEndTime());
        return R.ok();
    }

    /**
     * 移除黑名单
     */
    @DeleteMapping("/blacklist/{userId}")
    public R<Void> removeFromBlacklist(@PathVariable Long userId) {
        enrollmentService.removeFromBlacklist(userId);
        return R.ok();
    }

    /**
     * 获取黑名单列表
     */
    @GetMapping("/blacklist")
    public R<PageResult<Blacklist>> getBlacklist(@Valid PageQueryDTO query) {
        return R.ok(enrollmentService.getBlacklist(query));
    }
}
