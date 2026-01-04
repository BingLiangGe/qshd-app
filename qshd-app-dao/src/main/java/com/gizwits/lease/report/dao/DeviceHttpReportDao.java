package com.gizwits.lease.report.dao;

import com.gizwits.lease.report.entity.DeviceHttpReport;
import com.baomidou.mybatisplus.mapper.BaseMapper;

/**
 * <p>
  * 电池设备HTTP上报 Mapper 接口
 * </p>
 *
 * @author fuzball
 * @since 2018-10-25
 */
public interface DeviceHttpReportDao extends BaseMapper<DeviceHttpReport> {

    /**
     * 今日打卡电池数
     * @return
     */
    Integer getDaySignCount();
}