package com.lecture.statistics.controller;

import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.common.result.R;
import com.lecture.statistics.dto.BehaviorDTO;
import com.lecture.statistics.entity.UserBehavior;
import com.lecture.statistics.service.UserBehaviorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户行为控制器
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class BehaviorController {

    private final UserBehaviorService userBehaviorService;

    /**
     * 记录行为
     */
    @PostMapping("/behaviors")
    public R<Void> recordBehavior(@RequestHeader("X-User-Id") Long userId,
                                   @RequestBody @Valid BehaviorDTO dto) {
        userBehaviorService.recordBehavior(userId, dto.getBehaviorType(),
                dto.getTargetId(), dto.getTargetType(), dto.getDuration());
        return R.ok();
    }

    /**
     * 获取用户行为历史
     */
    @GetMapping("/users/{userId}/behaviors")
    public R<PageResult<UserBehavior>> getUserBehaviorHistory(
            @PathVariable Long userId,
            @RequestParam(required = false) String behaviorType,
            @Valid PageQueryDTO query) {
        return R.ok(userBehaviorService.getUserBehaviorHistory(userId, behaviorType, query));
    }

    /**
     * 获取浏览历史
     */
    @GetMapping("/users/{userId}/browse-history")
    public R<PageResult<UserBehavior>> getUserBrowseHistory(
            @PathVariable Long userId,
            @Valid PageQueryDTO query) {
        return R.ok(userBehaviorService.getUserBrowseHistory(userId, query));
    }

    /**
     * 获取学习档案
     */
    @GetMapping("/users/{userId}/learning-profile")
    public R<Map<String, Object>> getUserLearningProfile(@PathVariable Long userId) {
        return R.ok(userBehaviorService.getUserLearningProfile(userId));
    }
}
