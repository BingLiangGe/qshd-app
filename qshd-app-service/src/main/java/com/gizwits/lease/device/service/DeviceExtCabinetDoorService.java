package com.gizwits.lease.device.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.boliwei.BoliweiStateRParam;
import com.gizwits.lease.boliwei.qshd.BoliweiCtrlResponseParam;
import com.gizwits.lease.device.cabinet2.Cabinet2DoorCaptureShot;
import com.gizwits.lease.device.cabinet2.FullCabinetDoorData;
import com.gizwits.lease.device.cabinet2.protocol.CabinetAndrProtocol;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceExtCabinetDoor;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDoorDto;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDoorQueryDto;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetFaultDoorDto;
import com.gizwits.lease.dms.dto.DeviceDto;
import com.gizwits.lease.order.entity.OrderBase;

import java.text.ParseException;
import java.util.List;

/**
 * <p>
 * 电池柜门 服务类
 * </p>
 *
 * @author micheal
 * @since 2018-10-25
 */
public interface DeviceExtCabinetDoorService extends IService<DeviceExtCabinetDoor> {
    Page<DeviceExtCabinetDoorDto> list(Pageable<DeviceExtCabinetDoorQueryDto> queryDto);

    BoliweiStateRParam getBoliweiStateRParam(Device device);

    BoliweiStateRParam getBoliweiStateRParam(Device device, int timeMillis);

    /**
     * 设置柜子仓门的禁用和启用状态
     * micheal.chen
     * @param deviceExtCabinetDoorDto
     * @return
     */
    boolean setCabinetDoorEnableStatus(DeviceExtCabinetDoorDto deviceExtCabinetDoorDto);

    /**
     * 设置柜子仓门的禁用和启用状态 和 充电的 关闭和启用 状态
     * fuzbll
     * @param deviceExtCabinetDoorDto
     * @return
     */
    boolean setCabinetDoorAndChargeEnableStatus(DeviceExtCabinetDoorDto deviceExtCabinetDoorDto);

    /**
     * 根据柜子sno 和柜子仓门编号获取具体的仓门信息
     * micheal.chen
     * @param cabinetMac
     * @param serial
     * @return
     */
    DeviceExtCabinetDoor getDeviceExtCabinetDoor(String cabinetMac,Integer serial);

    /**
     * 获取柜子的仓门信息
     * micheal.chen
     * @param cabinetMac
     * @return
     */
    List<DeviceExtCabinetDoor> getDeviceExtCabinetDoorList(String cabinetMac);

    /**
     * 查询禁仓回访柜子信息
     */
    void sendCabinetDisableLogQuery();

    boolean updateDeviceExtCabinetDoor(DeviceExtCabinetDoor deviceExtCabinetDoor);

    Page<DeviceExtCabinetFaultDoorDto> cabinetDoorFaultList(Pageable<DeviceExtCabinetDoorQueryDto> queryDto);

    /**
     * 运维人员开指定仓门
     * @param deviceDto
     * @return
     */
    boolean openDoor(DeviceDto deviceDto) throws InterruptedException, ParseException;

    /**
     * 保存仓门的版本号到表device_ext_cabinet_door
     * @param cabinetDevce
     * @param cabinetAndrProtocol
     */
    void reportCabinetDoorVer(Device cabinetDevce, CabinetAndrProtocol cabinetAndrProtocol);
    /**
     * 更新柜子单元仓的，仓的禁用与否，电池信息等
     * @param deviceExtCabinetDoor
     * @return
     */
    boolean updateCabinetDoorBatteryInfo(DeviceExtCabinetDoor deviceExtCabinetDoor);

    /**
     * 上报整柜信息中，查询有无需要禁用预警的电池 以及更新快照
     * @param stateRParam
     * @param device
     */
    void cabinetReportAllDoorInfo(Device device ,BoliweiStateRParam stateRParam);

    /**
     *  电池归还时候，监测有无预警的电池需锁仓断充
     * @param device
     * @param param
     */
    String remandBarcodeWarning(Device device, BoliweiCtrlResponseParam param);

    /**
     * 2.0 柜门快照
     * @param cabinet2DoorCaptureShot
     */
   void  updateCabinet2DoorCaptureShot(Device cabinetDevice,Cabinet2DoorCaptureShot cabinet2DoorCaptureShot);

    /**
     *2.0 柜子整柜查询的时候柜子上报柜子中电池的电芯的最高的温度
     * @param cabinetDevice
     * @param fullCabinetDoorData
     * @return
     */
    boolean updateCabinetDoorBatteryTempture(Device cabinetDevice, FullCabinetDoorData fullCabinetDoorData);

    /**
     * 2.0 柜子在重新编码过程中产生了多余得仓门
     * @param cabinetDevice
     * @param querAllCabinetdoorNoList
     */
    void checkRemoveDontUseCabinetDoor(Device cabinetDevice,List<Integer> querAllCabinetdoorNoList);

    /**
     * 获取未删除的仓门的列表
     * @param cabinetMac
     * @return
     */
    List<DeviceExtCabinetDoor> getUnDeletedCabinetDoorListByCabinetMac(String cabinetMac);

    /**
     * 仓门版本列表
     * @return
     */
    List<Object> getDoorVersion();


    List<DeviceExtCabinetDoor> testBarCode();

}
