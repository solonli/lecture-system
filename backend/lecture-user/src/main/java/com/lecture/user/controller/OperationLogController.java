package com.lecture.user.controller;

import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.common.result.R;
import com.lecture.user.entity.SysOperationLog;
import com.lecture.user.service.SysOperationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 操作日志Controller
 */
@RestController
@RequestMapping("/api/v1/operation-logs")
@RequiredArgsConstructor
public class OperationLogController {

    private final SysOperationLogService sysOperationLogService;

    /**
     * 获取操作日志列表
     */
    @GetMapping
    public R<PageResult<SysOperationLog>> getLogList(PageQueryDTO query) {
        PageResult<SysOperationLog> result = sysOperationLogService.getLogList(query);
        return R.ok(result);
    }

    /**
     * 批量删除日志
     */
    @DeleteMapping
    public R<Void> batchDeleteLogs(@RequestBody List<Long> ids) {
        sysOperationLogService.removeByIds(ids);
        return R.ok();
    }
}
