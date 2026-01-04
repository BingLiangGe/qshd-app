package com.gizwits.lease.rebootlog.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.rebootlog.dto.DeviceRebootLogDto;
import com.gizwits.lease.rebootlog.entity.DeviceRebootLog;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author fuzball
 * @since 2018-12-28
 */
public interface DeviceRebootLogService extends IService<DeviceRebootLog> {
    Page<DeviceRebootLog> cabinetRebootlogList(Pageable<DeviceRebootLogDto> pageable);
}
