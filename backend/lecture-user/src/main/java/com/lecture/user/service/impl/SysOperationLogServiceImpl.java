package com.lecture.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.user.entity.SysOperationLog;
import com.lecture.user.mapper.SysOperationLogMapper;
import com.lecture.user.service.SysOperationLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 操作日志服务实现
 */
@Slf4j
@Service
public class SysOperationLogServiceImpl extends ServiceImpl<SysOperationLogMapper, SysOperationLog> implements SysOperationLogService {

    @Override
    public void recordLog(SysOperationLog operationLog) {
        try {
            save(operationLog);
        } catch (Exception e) {
            log.error("记录操作日志失败: {}", e.getMessage(), e);
        }
    }

    @Override
    public PageResult<SysOperationLog> getLogList(PageQueryDTO query) {
        Page<SysOperationLog> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<SysOperationLog> wrapper = new LambdaQueryWrapper<>();

        // 关键词搜索
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w
                    .like(SysOperationLog::getUsername, query.getKeyword())
                    .or().like(SysOperationLog::getModule, query.getKeyword())
                    .or().like(SysOperationLog::getDescription, query.getKeyword())
                    .or().like(SysOperationLog::getOperationType, query.getKeyword())
            );
        }

        // 按创建时间倒序
        wrapper.orderByDesc(SysOperationLog::getCreatedAt);

        Page<SysOperationLog> result = page(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), (int) result.getSize(), (int) result.getCurrent());
    }
}
