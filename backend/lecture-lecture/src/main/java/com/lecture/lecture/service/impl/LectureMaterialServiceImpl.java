package com.lecture.lecture.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.lecture.common.exception.BusinessException;
import com.lecture.lecture.entity.LectureMaterial;
import com.lecture.lecture.mapper.LectureMaterialMapper;
import com.lecture.lecture.service.LectureMaterialService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 讲座资料服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LectureMaterialServiceImpl implements LectureMaterialService {

    private final LectureMaterialMapper lectureMaterialMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LectureMaterial uploadMaterial(LectureMaterial material) {
        material.setDownloadCount(0);
        material.setCreatedAt(LocalDateTime.now());
        lectureMaterialMapper.insert(material);
        log.info("上传讲座资料成功, id={}, lectureId={}", material.getId(), material.getLectureId());
        return material;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMaterial(Long id) {
        LectureMaterial material = lectureMaterialMapper.selectById(id);
        if (material == null) {
            throw new BusinessException(BusinessException.ErrorCode.FILE_NOT_FOUND);
        }
        lectureMaterialMapper.deleteById(id);
        log.info("删除讲座资料成功, id={}", id);
    }

    @Override
    public List<LectureMaterial> getMaterialsByLectureId(Long lectureId) {
        LambdaQueryWrapper<LectureMaterial> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LectureMaterial::getLectureId, lectureId)
               .orderByAsc(LectureMaterial::getSortOrder)
               .orderByDesc(LectureMaterial::getCreatedAt);
        return lectureMaterialMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementDownloadCount(Long materialId) {
        LambdaUpdateWrapper<LectureMaterial> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(LectureMaterial::getId, materialId)
               .setSql("download_count = download_count + 1");
        lectureMaterialMapper.update(null, wrapper);
        log.info("增加资料下载次数, materialId={}", materialId);
    }
}
