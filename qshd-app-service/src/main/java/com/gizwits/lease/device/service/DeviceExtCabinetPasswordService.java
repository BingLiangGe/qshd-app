package com.gizwits.lease.device.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.entity.DeviceExtCabinetPassword;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 * 电池柜扩展信息-上报最近修改过的密码 服务类
 * </p>
 *
 * @author fuzball
 * @since 2018-08-29
 */
public interface DeviceExtCabinetPasswordService extends IService<DeviceExtCabinetPassword> {
    Page<DeviceExtCabinetPassword> cabinetPasswordList(Pageable<DeviceExtCabinetPassword> pageable);
}
