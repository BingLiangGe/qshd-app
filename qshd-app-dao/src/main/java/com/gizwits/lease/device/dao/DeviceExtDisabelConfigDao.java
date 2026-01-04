package com.gizwits.lease.device.dao;

import com.gizwits.lease.device.entity.DeviceExtDisabelConfig;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.device.entity.dto.DeviceExtDisableconfigQueryDto;

import java.util.List;

/**
 * <p>
  * 后台配置自动禁仓条码列表 Mapper 接口
 * </p>
 *
 * @author fuzball
 * @since 2020-05-15
 */
public interface DeviceExtDisabelConfigDao extends BaseMapper<DeviceExtDisabelConfig> {

    List<DeviceExtDisabelConfig> getList(DeviceExtDisableconfigQueryDto queryDto);
    Integer countNum(DeviceExtDisableconfigQueryDto queryDto);
}