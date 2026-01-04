package com.gizwits.lease.device.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.dms.device.entity.DeviceBattery;
import com.gizwits.lease.dms.dto.IndexDropDownBoxDto;

import java.util.List;

public interface DeviceBatteryDao  extends BaseMapper<DeviceBattery> {

    /**
     * 查询所有商家
     * @return
     */
    List<IndexDropDownBoxDto> getBusiness();

    /**
     * 查询代理商和运营商
     * @return
     */
    List<IndexDropDownBoxDto> getAgentAndOperator();

}
