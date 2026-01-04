package com.gizwits.lease.warning.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.warning.dto.WarningPhoneCallNoticeConfigDto;
import com.gizwits.lease.warning.entity.WarningPhoneCallNoticeConfig;

import java.util.List;

/**
 * 电话通知人员配置
 * 
 * @Author 胡剑波（Bruce）
 * @Date  2020/5/6 16:07
 * @Param 
 * @return 
 **/
public interface WarningPhoneCallNoticeConfigDao  extends BaseMapper<WarningPhoneCallNoticeConfig> {
    
    
    /**
     * 根据 地区 获取相关运营人员
     * 
     * @Author 胡剑波（Bruce）
     * @Date  2020/5/6 16:08
     * @Param [city]
     * @return java.util.List<com.gizwits.lease.warning.entity.WarningPhoneCallNoticeConfig>
     **/
    List<WarningPhoneCallNoticeConfigDto> queryListByCity(String city);

}