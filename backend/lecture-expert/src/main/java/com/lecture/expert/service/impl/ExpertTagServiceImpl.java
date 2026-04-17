package com.lecture.expert.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.lecture.common.exception.BusinessException;
import com.lecture.expert.entity.ExpertInfo;
import com.lecture.expert.entity.ExpertTag;
import com.lecture.expert.mapper.ExpertInfoMapper;
import com.lecture.expert.mapper.ExpertTagMapper;
import com.lecture.expert.service.ExpertTagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 专家标签服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExpertTagServiceImpl implements ExpertTagService {

    private final ExpertTagMapper expertTagMapper;
    private final ExpertInfoMapper expertInfoMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<ExpertTag> autoGenerateTags(Long expertId) {
        // 获取专家信息
        ExpertInfo expert = expertInfoMapper.selectById(expertId);
        if (expert == null) {
            throw new BusinessException(BusinessException.ErrorCode.EXPERT_NOT_FOUND);
        }

        List<ExpertTag> generatedTags = new ArrayList<>();
        String researchField = expert.getResearchField();

        if (StringUtils.isNotBlank(researchField)) {
            // 基于研究领域自动生成标签
            // 按常见分隔符拆分研究领域
            String[] fields = researchField.split("[,;、/，；]");
            LocalDateTime now = LocalDateTime.now();

            for (String field : fields) {
                String tagName = field.trim();
                if (StringUtils.isBlank(tagName)) {
                    continue;
                }

                // 检查是否已存在同名标签
                LambdaQueryWrapper<ExpertTag> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(ExpertTag::getExpertId, expertId)
                       .eq(ExpertTag::getTagName, tagName);
                ExpertTag existing = expertTagMapper.selectOne(wrapper);
                if (existing != null) {
                    continue;
                }

                ExpertTag tag = new ExpertTag();
                tag.setExpertId(expertId);
                tag.setTagName(tagName);
                tag.setTagType("AUTO");
                tag.setCreatedAt(now);
                expertTagMapper.insert(tag);
                generatedTags.add(tag);
            }
        }

        log.info("自动生成专家标签成功, expertId={}, count={}", expertId, generatedTags.size());
        return generatedTags;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExpertTag addTag(Long expertId, String tagName) {
        // 检查是否已存在同名标签
        LambdaQueryWrapper<ExpertTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExpertTag::getExpertId, expertId)
               .eq(ExpertTag::getTagName, tagName);
        ExpertTag existing = expertTagMapper.selectOne(wrapper);
        if (existing != null) {
            throw new BusinessException("该标签已存在");
        }

        ExpertTag tag = new ExpertTag();
        tag.setExpertId(expertId);
        tag.setTagName(tagName);
        tag.setTagType("MANUAL");
        tag.setCreatedAt(LocalDateTime.now());
        expertTagMapper.insert(tag);
        log.info("添加专家标签成功, expertId={}, tagName={}", expertId, tagName);
        return tag;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeTag(Long tagId) {
        ExpertTag tag = expertTagMapper.selectById(tagId);
        if (tag == null) {
            throw new BusinessException("标签不存在");
        }
        expertTagMapper.deleteById(tagId);
        log.info("删除专家标签成功, tagId={}", tagId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExpertTag updateTag(Long tagId, String tagName) {
        ExpertTag tag = expertTagMapper.selectById(tagId);
        if (tag == null) {
            throw new BusinessException("标签不存在");
        }

        tag.setTagName(tagName);
        expertTagMapper.updateById(tag);
        log.info("更新专家标签成功, tagId={}, tagName={}", tagId, tagName);
        return tag;
    }

    @Override
    public List<ExpertTag> getTagsByExpertId(Long expertId) {
        LambdaQueryWrapper<ExpertTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExpertTag::getExpertId, expertId)
               .orderByAsc(ExpertTag::getCreatedAt);
        return expertTagMapper.selectList(wrapper);
    }
}
