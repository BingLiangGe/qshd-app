package com.gizwits.lease.device.dao;

import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.dto.DeviceWaitTimeDto;
import com.gizwits.lease.device.dto.DeviceWaitTimeQueryDto;
import com.gizwits.lease.device.entity.DeviceWaitTime;
import com.baomidou.mybatisplus.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
  *  Mapper 接口
 * </p>
 *
 * @author zsy
 * @since 2019-06-18
 */
public interface DeviceWaitTimeDao extends BaseMapper<DeviceWaitTime> {

    List<DeviceWaitTimeDto> getPagExport(Pageable<DeviceWaitTimeQueryDto> pageable, DeviceWaitTimeQueryDto dto);

    List<DeviceWaitTimeDto> getCountPagExport(Pageable<DeviceWaitTimeQueryDto> pageable, DeviceWaitTimeQueryDto dto);

}