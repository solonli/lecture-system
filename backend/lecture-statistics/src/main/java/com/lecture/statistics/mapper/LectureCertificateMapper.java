package com.lecture.statistics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lecture.statistics.entity.LectureCertificate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 讲座证书Mapper
 */
@Mapper
public interface LectureCertificateMapper extends BaseMapper<LectureCertificate> {

    /**
     * 根据证书编号查询
     */
    LectureCertificate selectByCertificateNo(@Param("certificateNo") String certificateNo);
}
