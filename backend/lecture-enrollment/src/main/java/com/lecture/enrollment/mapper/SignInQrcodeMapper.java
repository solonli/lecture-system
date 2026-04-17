package com.lecture.enrollment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lecture.enrollment.entity.SignInQrcode;
import org.apache.ibatis.annotations.Mapper;

/**
 * 签到二维码Mapper
 */
@Mapper
public interface SignInQrcodeMapper extends BaseMapper<SignInQrcode> {
}
