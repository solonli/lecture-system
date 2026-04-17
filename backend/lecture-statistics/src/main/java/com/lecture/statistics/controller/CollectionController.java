package com.lecture.statistics.controller;

import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.common.result.R;
import com.lecture.statistics.dto.CollectionDTO;
import com.lecture.statistics.entity.UserCollection;
import com.lecture.statistics.service.UserCollectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 收藏管理控制器
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CollectionController {

    private final UserCollectionService userCollectionService;

    /**
     * 收藏
     */
    @PostMapping("/collections")
    public R<Void> collect(@RequestHeader("X-User-Id") Long userId,
                            @RequestBody @Valid CollectionDTO dto) {
        userCollectionService.collect(userId, dto.getTargetId(), dto.getTargetType());
        return R.ok();
    }

    /**
     * 取消收藏
     */
    @DeleteMapping("/collections")
    public R<Void> uncollect(@RequestHeader("X-User-Id") Long userId,
                              @RequestBody @Valid CollectionDTO dto) {
        userCollectionService.uncollect(userId, dto.getTargetId(), dto.getTargetType());
        return R.ok();
    }

    /**
     * 检查是否已收藏
     */
    @GetMapping("/collections/check")
    public R<Boolean> isCollected(@RequestHeader("X-User-Id") Long userId,
                                   @RequestParam Long targetId,
                                   @RequestParam String targetType) {
        return R.ok(userCollectionService.isCollected(userId, targetId, targetType));
    }

    /**
     * 获取收藏列表
     */
    @GetMapping("/users/{userId}/collections")
    public R<PageResult<UserCollection>> getUserCollections(
            @PathVariable Long userId,
            @RequestParam(required = false) String targetType,
            @Valid PageQueryDTO query) {
        return R.ok(userCollectionService.getUserCollections(userId, targetType, query));
    }
}
