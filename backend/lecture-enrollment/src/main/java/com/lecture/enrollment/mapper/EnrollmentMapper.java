package com.lecture.enrollment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lecture.enrollment.entity.Enrollment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 报名记录Mapper
 */
@Mapper
public interface EnrollmentMapper extends BaseMapper<Enrollment> {

    /**
     * 统计讲座报名人数
     */
    int countByLectureIdAndStatus(@Param("lectureId") Long lectureId, @Param("status") String status);
}
