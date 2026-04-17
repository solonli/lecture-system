package com.lecture.expert.service;

import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.result.PageResult;
import com.lecture.expert.entity.ExpertInfo;

import java.util.List;

/**
 * 专家服务接口
 */
public interface ExpertService {

    /**
     * 创建专家
     */
    ExpertInfo createExpert(ExpertInfo expert);

    /**
     * 更新专家信息
     */
    ExpertInfo updateExpert(ExpertInfo expert);

    /**
     * 删除专家
     */
    void deleteExpert(Long id);

    /**
     * 获取专家详情
     */
    ExpertInfo getExpertById(Long id);

    /**
     * 分页查询专家列表
     */
    PageResult<ExpertInfo> getExpertList(PageQueryDTO query, String keyword, String field);

    /**
     * 批量导入专家
     */
    int batchImportExperts(List<ExpertInfo> experts);

    /**
     * 批量导出专家
     */
    List<ExpertInfo> batchExportExperts();

    /**
     * 更新专家状态
     */
    void updateExpertStatus(Long id, String status);

    /**
     * 更新预约状态
     */
    void updateBookingStatus(Long id, String bookingStatus);

    /**
     * 获取专家的讲座列表（通过Feign调用讲座服务）
     */
    List<Object> getExpertLectures(Long expertId);

    /**
     * 获取专家评分（通过Feign调用评价服务）
     */
    Object getExpertRating(Long expertId);

    /**
     * 搜索专家
     */
    List<ExpertInfo> searchExperts(String keyword);
}
