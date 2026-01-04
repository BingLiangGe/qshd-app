package com.gizwits.lease.electricvehicle.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryDto;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryQueryDto;
import com.gizwits.lease.electricvehicle.entity.ElectricVehicle;
import io.swagger.models.auth.In;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 车辆登记表
 */
public interface ElectricVehicleDao extends BaseMapper<ElectricVehicle> {

    List<ElectricVehicle> list(ElectricVehicle electricVehicle);


    Integer useElectricVehicle(Integer enterpriseId);

    Integer lastUseElectricVehicle(Integer enterpriseId);

    Integer countVehicle();



}
