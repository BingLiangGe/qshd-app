package com.gizwits.lease.device.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.entity.DeviceExtBattery;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryDto;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryQueryDto;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryUpdateDto;
import com.gizwits.lease.device.entity.form.BatteryGpsForm;
import com.gizwits.lease.model.DeviceLocationGpsModel;

/**
 * <p>
 * 电池 服务类
 * </p>
 *
 * @author yuqing
 * @since 2018-04-18
 */
public interface DeviceExtBatteryService extends IService<DeviceExtBattery> {

    Page<DeviceExtBatteryDto> list(Pageable<DeviceExtBatteryQueryDto> queryDtoPageable);

    DeviceExtBatteryDto detail(String sno);

    int update(DeviceExtBatteryUpdateDto updateDto);

    DeviceExtBattery saveBarCode(String barCode);

	DeviceLocationGpsModel getBatteryGpsByGizwitsAPI(BatteryGpsForm from);

	DeviceLocationGpsModel getCabinetGpsByGizwitsAPI(BatteryGpsForm from);

    DeviceExtBattery getDeviceExtBatteryByBarCode(String barCode);
}
