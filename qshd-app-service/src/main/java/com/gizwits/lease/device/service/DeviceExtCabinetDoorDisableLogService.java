package com.gizwits.lease.device.service;

import com.gizwits.lease.device.entity.DeviceExtCabinetDoorDisableLog;
import com.baomidou.mybatisplus.service.IService;

import java.util.List;

/**
 * <p>
 * 禁仓回访日志记录 服务类
 * </p>
 *
 * @author fuzball
 * @since 2020-04-26
 */
public interface DeviceExtCabinetDoorDisableLogService extends IService<DeviceExtCabinetDoorDisableLog> {
    /**
     * 根据柜子mac和柜子仓门编号获取具体的回访信息
     *
     * @param cabinetMac
     * @param idx
     * @return
     */
    DeviceExtCabinetDoorDisableLog getDeviceExtCabinetDoor(String cabinetMac,Integer idx);

    /**
     * 根据柜子mac获取具体的回访信息
     * @param cabinetMac
     * @return
     */
    List<DeviceExtCabinetDoorDisableLog> getDeviceExtCabinetDoor(String cabinetMac);

    /**
     * 查询10分钟前禁仓过的柜子仓信息
     * @return
     */
    List<DeviceExtCabinetDoorDisableLog> getDeviceExtCabinetDoor();

    /**
     * 查询10分钟前禁仓过的柜子，需要下发指令
     * @return
     */
    List<DeviceExtCabinetDoorDisableLog> getDeviceExtCabinetDoorGroupMac();
}
