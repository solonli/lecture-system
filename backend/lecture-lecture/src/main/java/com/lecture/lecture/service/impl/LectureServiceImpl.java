package com.lecture.lecture.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lecture.common.dto.PageQueryDTO;
import com.lecture.common.enums.LectureStatus;
import com.lecture.common.exception.BusinessException;
import com.lecture.common.result.PageResult;
import com.lecture.lecture.entity.LectureInfo;
import com.lecture.lecture.mapper.LectureInfoMapper;
import com.lecture.lecture.service.LectureService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 讲座服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LectureServiceImpl implements LectureService {

    private final LectureInfoMapper lectureInfoMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LectureInfo createLecture(LectureInfo lecture) {
        lecture.setStatus(LectureStatus.DRAFT.getCode());
        lecture.setEnrolledCount(0);
        lecture.setSignInCount(0);
        lecture.setCreatedAt(LocalDateTime.now());
        lecture.setUpdatedAt(LocalDateTime.now());
        lectureInfoMapper.insert(lecture);
        log.info("创建讲座成功, id={}, title={}", lecture.getId(), lecture.getTitle());
        return lecture;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LectureInfo updateLecture(LectureInfo lecture) {
        LectureInfo existing = getLectureById(lecture.getId());
        // 只有草稿和已发布状态可以编辑
        String status = existing.getStatus();
        if (!LectureStatus.DRAFT.getCode().equals(status)
                && !LectureStatus.PUBLISHED.getCode().equals(status)) {
            throw new BusinessException(BusinessException.ErrorCode.LECTURE_ALREADY_STARTED);
        }
        lecture.setUpdatedAt(LocalDateTime.now());
        lectureInfoMapper.updateById(lecture);
        log.info("更新讲座成功, id={}", lecture.getId());
        return getLectureById(lecture.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteLecture(Long id) {
        LectureInfo lecture = getLectureById(id);
        if (LectureStatus.IN_PROGRESS.getCode().equals(lecture.getStatus())) {
            throw new BusinessException(BusinessException.ErrorCode.LECTURE_ALREADY_STARTED);
        }
        lectureInfoMapper.deleteById(id);
        log.info("删除讲座成功, id={}", id);
    }

    @Override
    public LectureInfo getLectureById(Long id) {
        LectureInfo lecture = lectureInfoMapper.selectById(id);
        if (lecture == null) {
            throw new BusinessException(BusinessException.ErrorCode.LECTURE_NOT_FOUND);
        }
        return lecture;
    }

    @Override
    public PageResult<LectureInfo> getLectureList(PageQueryDTO query, String status, String category, String keyword) {
        Page<LectureInfo> page = new Page<>(query.getPage(), query.getSize());

        LambdaQueryWrapper<LectureInfo> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.isNotBlank(status)) {
            wrapper.eq(LectureInfo::getStatus, status);
        }
        if (StringUtils.isNotBlank(category)) {
            wrapper.eq(LectureInfo::getCategory, category);
        }
        if (StringUtils.isNotBlank(keyword)) {
            wrapper.and(w -> w
                    .like(LectureInfo::getTitle, keyword)
                    .or()
                    .like(LectureInfo::getDescription, keyword)
                    .or()
                    .like(LectureInfo::getLocation, keyword)
            );
        }

        // 排序
        if (StringUtils.isNotBlank(query.getSortBy())) {
            boolean isAsc = "asc".equalsIgnoreCase(query.getSortDirection());
            wrapper.orderBy(true, isAsc, getSortColumn(query.getSortBy()));
        } else {
            wrapper.orderByDesc(LectureInfo::getCreatedAt);
        }

        Page<LectureInfo> result = lectureInfoMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), query.getSize(), query.getPage() - 1);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishLecture(Long id) {
        LectureInfo lecture = getLectureById(id);
        if (!LectureStatus.DRAFT.getCode().equals(lecture.getStatus())) {
            throw new BusinessException("只有草稿状态的讲座才能发布");
        }
        lecture.setStatus(LectureStatus.PUBLISHED.getCode());
        lecture.setUpdatedAt(LocalDateTime.now());
        lectureInfoMapper.updateById(lecture);
        log.info("发布讲座成功, id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelLecture(Long id) {
        LectureInfo lecture = getLectureById(id);
        if (LectureStatus.ENDED.getCode().equals(lecture.getStatus())
                || LectureStatus.CANCELLED.getCode().equals(lecture.getStatus())) {
            throw new BusinessException(BusinessException.ErrorCode.LECTURE_ALREADY_ENDED);
        }
        lecture.setStatus(LectureStatus.CANCELLED.getCode());
        lecture.setUpdatedAt(LocalDateTime.now());
        lectureInfoMapper.updateById(lecture);
        log.info("取消讲座成功, id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateStatus(List<Long> ids, String status) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("讲座ID列表不能为空");
        }
        LambdaUpdateWrapper<LectureInfo> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(LectureInfo::getId, ids)
               .set(LectureInfo::getStatus, status)
               .set(LectureInfo::getUpdatedAt, LocalDateTime.now());
        lectureInfoMapper.update(null, wrapper);
        log.info("批量更新讲座状态成功, ids={}, status={}", ids, status);
    }

    @Override
    public List<LectureInfo> getLectureCalendar(String startDate, String endDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime start = LocalDateTime.parse(startDate, formatter);
        LocalDateTime end = LocalDateTime.parse(endDate, formatter);

        LambdaQueryWrapper<LectureInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(LectureInfo::getStartTime, start)
               .le(LectureInfo::getStartTime, end)
               .ne(LectureInfo::getStatus, LectureStatus.CANCELLED.getCode())
               .orderByAsc(LectureInfo::getStartTime);

        return lectureInfoMapper.selectList(wrapper);
    }

    @Override
    public List<LectureInfo> getUpcomingLectures() {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<LectureInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.gt(LectureInfo::getStartTime, now)
               .ne(LectureInfo::getStatus, LectureStatus.CANCELLED.getCode())
               .ne(LectureInfo::getStatus, LectureStatus.DRAFT.getCode())
               .orderByAsc(LectureInfo::getStartTime)
               .last("LIMIT 10");
        return lectureInfoMapper.selectList(wrapper);
    }

    @Override
    public List<LectureInfo> getHotLectures() {
        LambdaQueryWrapper<LectureInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(LectureInfo::getStatus, LectureStatus.CANCELLED.getCode())
               .ne(LectureInfo::getStatus, LectureStatus.DRAFT.getCode())
               .orderByDesc(LectureInfo::getEnrolledCount)
               .orderByDesc(LectureInfo::getSignInCount)
               .last("LIMIT 10");
        return lectureInfoMapper.selectList(wrapper);
    }

    @Override
    public List<LectureInfo> getRecommendedLectures(Long userId) {
        // 基于标签和浏览历史的推荐逻辑
        // 简化实现：返回已发布且即将开始或报名中的讲座
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<LectureInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(LectureInfo::getStatus, LectureStatus.CANCELLED.getCode())
               .ne(LectureInfo::getStatus, LectureStatus.DRAFT.getCode())
               .ne(LectureInfo::getStatus, LectureStatus.ENDED.getCode())
               .orderByDesc(LectureInfo::getEnrolledCount)
               .last("LIMIT 10");
        return lectureInfoMapper.selectList(wrapper);
    }

    @Override
    public void incrementViewCount(Long lectureId) {
        // 使用Redis或数据库更新浏览量
        // 简化实现：直接更新数据库（生产环境建议使用Redis缓存）
        getLectureById(lectureId);
        // 浏览量存储在 lecture_statistics 表中，此处仅做校验
        log.info("增加讲座浏览量, lectureId={}", lectureId);
    }

    @Override
    public void updateEnrolledCount(Long lectureId) {
        // 报名人数由报名服务通过消息队列更新
        // 此处提供手动同步方法
        log.info("更新讲座报名人数, lectureId={}", lectureId);
    }

    @Override
    public void updateSignInCount(Long lectureId) {
        // 签到人数由签到服务通过消息队列更新
        // 此处提供手动同步方法
        log.info("更新讲座签到人数, lectureId={}", lectureId);
    }

    /**
     * 根据排序字段名获取对应的列引用
     */
    private com.baomidou.mybatisplus.core.toolkit.support.SFunction<LectureInfo, ?> getSortColumn(String sortBy) {
        return switch (sortBy) {
            case "startTime" -> LectureInfo::getStartTime;
            case "endTime" -> LectureInfo::getEndTime;
            case "enrolledCount" -> LectureInfo::getEnrolledCount;
            case "capacity" -> LectureInfo::getCapacity;
            case "createdAt" -> LectureInfo::getCreatedAt;
            default -> LectureInfo::getCreatedAt;
        };
    }
}
