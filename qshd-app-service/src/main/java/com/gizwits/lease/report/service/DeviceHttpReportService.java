package com.gizwits.lease.report.service;

import com.gizwits.lease.report.dto.OfflineOperationBatteryListDto;
import com.gizwits.lease.report.entity.DeviceHttpReport;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 * 电池设备HTTP上报 服务类
 * </p>
 *
 * @author fuzball
 * @since 2018-10-25
 */
public interface DeviceHttpReportService extends IService<DeviceHttpReport> {

    DeviceHttpReport selectByBarcode(String barcode);

    DeviceHttpReport selectByCabinetDoor(String mac,String door);

    void saveDynamicChangeBatteryInfo(OfflineOperationBatteryListDto batteryListDto);

    /**
     * 今日打卡电池数
     * @return
     */
    Integer getDaySignCount();

}
