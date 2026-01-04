package com.gizwits.lease.warning.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.warning.dto.WarningPhoneCallNoticeRecordDto;
import com.gizwits.lease.warning.entity.WarningPhoneCallNoticeRecord;

/**
 * 预警电话通知记录
 * 
 * @Author 胡剑波（Bruce）
 * @Date  2020/5/7 19:38
 * @Param 
 * @return 
 **/
public interface WarningPhoneCallNoticeRecordDao extends BaseMapper<WarningPhoneCallNoticeRecord> {

    /**
     * 新增记录
     * 
     * @Author 胡剑波（Bruce）
     * @Date  2020/5/8 9:18
     * @Param [record]
     * @return java.lang.Integer
     **/
    Integer insert(WarningPhoneCallNoticeRecord record);

    
    /**
     * 根据 预警记录id 查询电话记录
     * 
     * @Author 胡剑波（Bruce）
     * @Date  2020/5/8 9:19
     * @Param [id]
     * @return com.gizwits.lease.warning.dto.WarningPhoneCallNoticeRecordDto
     **/
    WarningPhoneCallNoticeRecordDto queryRecordByWarningInfoId(Integer id);

}