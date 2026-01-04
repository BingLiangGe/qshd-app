package com.gizwits.lease.electricvehicle.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryDto;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryQueryDto;
import com.gizwits.lease.electricvehicle.entity.ElectricVehicle;
import com.gizwits.lease.xls.bean.DataImportResult;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

import java.io.IOException;
import java.io.InputStream;

/**
 * 车辆业务逻辑类
 */
public interface ElectricVehicleService extends IService<ElectricVehicle> {
    /**
     * 导入车辆
     * @param is
     * @return
     * @throws IOException
     * @throws InvalidFormatException
     */
    DataImportResult importVehicle(InputStream is) throws IOException, InvalidFormatException;

    /**
     * 根据车牌号 与 车架号 判断车辆是否存在
     * @param electricVehicle
     * @return
     */
    Boolean doesItExist(ElectricVehicle electricVehicle);

    /**
     * 分页列表查询
     * @param queryPageable
     * @return
     */
    Page<ElectricVehicle> list(Pageable<ElectricVehicle> queryPageable);


    /**
     * 根据商户查询已使用的车辆
     * @param enterpriseId
     * @return
     */
    Integer useElectricVehicle(Integer enterpriseId);


    /**
     *上个月使用车辆
     */
    Integer lastUseElectricVehicle(Integer enterpriseId);

    /**
     * 当前时间使用车辆总数
     * @return
     */
    Integer countVehicle();


    /**
     * 当前需要返点车辆
     */
    Integer nowReturnPoint();
}
