package com.lecture.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.user.entity.SysOperationLog;

/**
 * 操作日志服务接口
 */
public interface SysOperationLogService extends IService<SysOperationLog> {

    /**
     * 记录操作日志
     */
    void recordLog(SysOperationLog log);

    /**
     * 分页查询操作日志列表
     */
    PageResult<SysOperationLog> getLogList(PageQueryDTO query);
}
