package com.lecture.lecture.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lecture.common.exception.BusinessException;
import com.lecture.lecture.entity.LectureTag;
import com.lecture.lecture.mapper.LectureTagMapper;
import com.lecture.lecture.service.LectureTagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 讲座标签服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LectureTagServiceImpl implements LectureTagService {

    private final LectureTagMapper lectureTagMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LectureTag addTag(Long lectureId, String tagName) {
        // 检查是否已存在同名标签
        LambdaQueryWrapper<LectureTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LectureTag::getLectureId, lectureId)
               .eq(LectureTag::getTagName, tagName);
        LectureTag existing = lectureTagMapper.selectOne(wrapper);
        if (existing != null) {
            throw new BusinessException("该标签已存在");
        }

        LectureTag tag = new LectureTag();
        tag.setLectureId(lectureId);
        tag.setTagName(tagName);
        tag.setCreatedAt(LocalDateTime.now());
        lectureTagMapper.insert(tag);
        log.info("添加讲座标签成功, lectureId={}, tagName={}", lectureId, tagName);
        return tag;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeTag(Long tagId) {
        LectureTag tag = lectureTagMapper.selectById(tagId);
        if (tag == null) {
            throw new BusinessException("标签不存在");
        }
        lectureTagMapper.deleteById(tagId);
        log.info("删除讲座标签成功, tagId={}", tagId);
    }

    @Override
    public List<LectureTag> getTagsByLectureId(Long lectureId) {
        LambdaQueryWrapper<LectureTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LectureTag::getLectureId, lectureId)
               .orderByAsc(LectureTag::getCreatedAt);
        return lectureTagMapper.selectList(wrapper);
    }
}
