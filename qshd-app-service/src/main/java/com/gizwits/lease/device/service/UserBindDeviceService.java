package com.gizwits.lease.device.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.entity.UserBindDevice;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.device.entity.dto.DeviceSnoDto;
import com.gizwits.lease.device.entity.dto.UserBindDeviceDto;
import com.gizwits.lease.device.entity.dto.UserDeviceDto;
import com.gizwits.lease.device.entity.dto.UserDeviceQueryDto;

/**
 * <p>
 * 用户绑定设备表 服务类
 * </p>
 *
 * @author yinhui
 * @since 2018-01-22
 */
public interface UserBindDeviceService extends IService<UserBindDevice> {

    Page<UserBindDevice> list(Pageable<DeviceSnoDto> pageable);

    /**
     * 查询用户已绑定设备
     */
    Page<UserDeviceDto> getUserDeviceList(Pageable<UserDeviceQueryDto> pageable);

    UserBindDevice bindDevice(UserBindDeviceDto deviceDto);

    void unBindDevice(String sno);
}
