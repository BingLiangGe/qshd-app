package com.gizwits.lease.device.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.lease.device.entity.DeviceExtCabinetDoorDisableLog;
import com.gizwits.lease.device.dao.DeviceExtCabinetDoorDisableLogDao;
import com.gizwits.lease.device.service.DeviceExtCabinetDoorDisableLogService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 禁仓回访日志记录 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2020-04-26
 */
@Service
public class DeviceExtCabinetDoorDisableLogServiceImpl extends ServiceImpl<DeviceExtCabinetDoorDisableLogDao, DeviceExtCabinetDoorDisableLog> implements DeviceExtCabinetDoorDisableLogService {

    /**
     * 根据柜子mac和柜子仓门编号获取具体的回访信息
     *
     * @param cabinetMac
     * @param idx
     * @return
     */
    @Override
    public DeviceExtCabinetDoorDisableLog getDeviceExtCabinetDoor(String cabinetMac, Integer idx) {
        EntityWrapper<DeviceExtCabinetDoorDisableLog> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("cabinet_mac", cabinetMac)
                .eq("door", idx).eq("is_delete",0);
        DeviceExtCabinetDoorDisableLog deviceExtCabinetDoorDisableLog = selectOne(entityWrapper);
        return deviceExtCabinetDoorDisableLog;
    }

    /**
     * 根据柜子mac获取具体的回访信息
     *
     * @param cabinetMac
     * @return
     */
    @Override
    public List<DeviceExtCabinetDoorDisableLog> getDeviceExtCabinetDoor(String cabinetMac) {
        EntityWrapper<DeviceExtCabinetDoorDisableLog> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("cabinet_mac", cabinetMac).eq("is_delete",0);
        List<DeviceExtCabinetDoorDisableLog> deviceExtCabinetDoorDisableLog = selectList(entityWrapper);
        return deviceExtCabinetDoorDisableLog;
    }

    /**
     * 查询10分钟前禁仓过的柜子仓信息
     *
     * @return
     */
    @Override
    public List<DeviceExtCabinetDoorDisableLog> getDeviceExtCabinetDoor() {
        Calendar stat = Calendar.getInstance();
        stat.add(Calendar.MINUTE,-10);
        Date utime = stat.getTime();
        EntityWrapper<DeviceExtCabinetDoorDisableLog> entityWrapper = new EntityWrapper<>();
        entityWrapper.le("utime", utime).eq("is_delete",0);
        List<DeviceExtCabinetDoorDisableLog> deviceExtCabinetDoorDisableLog = selectList(entityWrapper);
        return deviceExtCabinetDoorDisableLog;
    }

    /**
     * 查询10分钟前禁仓过的柜子，需要下发指令
     *
     * @return
     */
    @Override
    public List<DeviceExtCabinetDoorDisableLog> getDeviceExtCabinetDoorGroupMac() {
        Calendar stat = Calendar.getInstance();
        stat.set(Calendar.MINUTE,-10);
        Date utime = stat.getTime();
        EntityWrapper<DeviceExtCabinetDoorDisableLog> entityWrapper = new EntityWrapper<>();
        entityWrapper.le("utime", utime).eq("is_delete",0).groupBy("cabinet_mac");
        List<DeviceExtCabinetDoorDisableLog> deviceExtCabinetDoorDisableLog = selectList(entityWrapper);
        return deviceExtCabinetDoorDisableLog;
    }
}
