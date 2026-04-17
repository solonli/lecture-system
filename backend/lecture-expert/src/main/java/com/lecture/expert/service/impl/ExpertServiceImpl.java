package com.lecture.expert.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.exception.BusinessException;
import com.lecture.common.result.PageResult;
import com.lecture.expert.entity.ExpertInfo;
import com.lecture.expert.mapper.ExpertInfoMapper;
import com.lecture.expert.service.ExpertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 专家服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExpertServiceImpl implements ExpertService {

    private final ExpertInfoMapper expertInfoMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExpertInfo createExpert(ExpertInfo expert) {
        // 检查userId是否已关联
        LambdaQueryWrapper<ExpertInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExpertInfo::getUserId, expert.getUserId());
        ExpertInfo existing = expertInfoMapper.selectOne(wrapper);
        if (existing != null) {
            throw new BusinessException("该用户已关联专家信息");
        }

        expert.setStatus("ACTIVE");
        expert.setBookingStatus("AVAILABLE");
        expert.setCreatedAt(LocalDateTime.now());
        expert.setUpdatedAt(LocalDateTime.now());
        expertInfoMapper.insert(expert);
        log.info("创建专家成功, id={}, name={}", expert.getId(), expert.getName());
        return expert;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExpertInfo updateExpert(ExpertInfo expert) {
        ExpertInfo existing = getExpertById(expert.getId());
        expert.setUpdatedAt(LocalDateTime.now());
        expertInfoMapper.updateById(expert);
        log.info("更新专家信息成功, id={}", expert.getId());
        return getExpertById(expert.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteExpert(Long id) {
        getExpertById(id);
        expertInfoMapper.deleteById(id);
        log.info("删除专家成功, id={}", id);
    }

    @Override
    public ExpertInfo getExpertById(Long id) {
        ExpertInfo expert = expertInfoMapper.selectById(id);
        if (expert == null) {
            throw new BusinessException(BusinessException.ErrorCode.EXPERT_NOT_FOUND);
        }
        return expert;
    }

    @Override
    public PageResult<ExpertInfo> getExpertList(PageQueryDTO query, String keyword, String field) {
        Page<ExpertInfo> page = new Page<>(query.getPage(), query.getSize());

        LambdaQueryWrapper<ExpertInfo> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.isNotBlank(keyword)) {
            wrapper.and(w -> w
                    .like(ExpertInfo::getName, keyword)
                    .or()
                    .like(ExpertInfo::getOrganization, keyword)
                    .or()
                    .like(ExpertInfo::getResearchField, keyword)
                    .or()
                    .like(ExpertInfo::getTitle, keyword)
            );
        }

        if (StringUtils.isNotBlank(field)) {
            wrapper.like(ExpertInfo::getResearchField, field);
        }

        // 排序
        if (StringUtils.isNotBlank(query.getSortBy())) {
            boolean isAsc = "asc".equalsIgnoreCase(query.getSortDirection());
            wrapper.orderBy(true, isAsc, getSortColumn(query.getSortBy()));
        } else {
            wrapper.orderByDesc(ExpertInfo::getCreatedAt);
        }

        Page<ExpertInfo> result = expertInfoMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), query.getSize(), query.getPage() - 1);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchImportExperts(List<ExpertInfo> experts) {
        if (experts == null || experts.isEmpty()) {
            throw new BusinessException("导入数据不能为空");
        }

        int successCount = 0;
        LocalDateTime now = LocalDateTime.now();
        for (ExpertInfo expert : experts) {
            try {
                // 检查userId是否已关联
                LambdaQueryWrapper<ExpertInfo> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(ExpertInfo::getUserId, expert.getUserId());
                ExpertInfo existing = expertInfoMapper.selectOne(wrapper);
                if (existing != null) {
                    log.warn("跳过已存在的专家, userId={}", expert.getUserId());
                    continue;
                }

                expert.setStatus("ACTIVE");
                expert.setBookingStatus("AVAILABLE");
                expert.setCreatedAt(now);
                expert.setUpdatedAt(now);
                expertInfoMapper.insert(expert);
                successCount++;
            } catch (Exception e) {
                log.error("导入专家失败, name={}", expert.getName(), e);
            }
        }
        log.info("批量导入专家完成, 成功{}条", successCount);
        return successCount;
    }

    @Override
    public List<ExpertInfo> batchExportExperts() {
        LambdaQueryWrapper<ExpertInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExpertInfo::getStatus, "ACTIVE")
               .orderByAsc(ExpertInfo::getId);
        return expertInfoMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateExpertStatus(Long id, String status) {
        getExpertById(id);
        LambdaUpdateWrapper<ExpertInfo> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ExpertInfo::getId, id)
               .set(ExpertInfo::getStatus, status)
               .set(ExpertInfo::getUpdatedAt, LocalDateTime.now());
        expertInfoMapper.update(null, wrapper);
        log.info("更新专家状态成功, id={}, status={}", id, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBookingStatus(Long id, String bookingStatus) {
        getExpertById(id);
        LambdaUpdateWrapper<ExpertInfo> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ExpertInfo::getId, id)
               .set(ExpertInfo::getBookingStatus, bookingStatus)
               .set(ExpertInfo::getUpdatedAt, LocalDateTime.now());
        expertInfoMapper.update(null, wrapper);
        log.info("更新专家预约状态成功, id={}, bookingStatus={}", id, bookingStatus);
    }

    @Override
    public List<Object> getExpertLectures(Long expertId) {
        // 通过Feign调用讲座服务获取专家的讲座列表
        // 简化实现：返回空列表，实际应通过Feign Client调用
        getExpertById(expertId);
        log.info("获取专家讲座列表, expertId={}", expertId);
        return new ArrayList<>();
    }

    @Override
    public Object getExpertRating(Long expertId) {
        // 通过Feign调用评价服务获取专家评分
        // 简化实现：返回默认值，实际应通过Feign Client调用
        getExpertById(expertId);
        log.info("获取专家评分, expertId={}", expertId);
        return java.util.Map.of("expertId", expertId, "avgRating", 0.0, "totalReviews", 0);
    }

    @Override
    public List<ExpertInfo> searchExperts(String keyword) {
        if (StringUtils.isBlank(keyword)) {
            throw new BusinessException("搜索关键词不能为空");
        }
        LambdaQueryWrapper<ExpertInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExpertInfo::getStatus, "ACTIVE")
               .and(w -> w
                       .like(ExpertInfo::getName, keyword)
                       .or()
                       .like(ExpertInfo::getOrganization, keyword)
                       .or()
                       .like(ExpertInfo::getResearchField, keyword)
                       .or()
                       .like(ExpertInfo::getTitle, keyword)
               )
               .orderByDesc(ExpertInfo::getCreatedAt)
               .last("LIMIT 20");
        return expertInfoMapper.selectList(wrapper);
    }

    /**
     * 根据排序字段名获取对应的列引用
     */
    private com.baomidou.mybatisplus.core.toolkit.support.SFunction<ExpertInfo, ?> getSortColumn(String sortBy) {
        return switch (sortBy) {
            case "name" -> ExpertInfo::getName;
            case "createdAt" -> ExpertInfo::getCreatedAt;
            case "organization" -> ExpertInfo::getOrganization;
            default -> ExpertInfo::getCreatedAt;
        };
    }
}
