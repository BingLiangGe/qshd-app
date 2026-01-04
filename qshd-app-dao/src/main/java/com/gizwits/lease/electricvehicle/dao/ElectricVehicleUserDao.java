package com.gizwits.lease.electricvehicle.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.electricvehicle.entity.ElectricVehicle;
import com.gizwits.lease.electricvehicle.entity.ElectricVehicleUser;
import com.gizwits.lease.electricvehicle.entity.dto.ElectricVehicleUserDto;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 车辆用户关联表
 */
public interface ElectricVehicleUserDao extends BaseMapper<ElectricVehicleUser> {

    /**
     * 车辆绑定列表(分页)
     * @param electricVehicleUser
     * @return
     */
    List<ElectricVehicleUserDto> list(Pageable<ElectricVehicleUserDto> pageable,ElectricVehicleUserDto electricVehicleUser);

    /**
     * 车辆绑定列表
     * @param electricVehicleUser
     * @return
     */
    List<ElectricVehicleUserDto> list2(ElectricVehicleUserDto electricVehicleUser);


    /**
     * 车辆绑定使用列表
     * @param electricVehicleUser
     * @return
     */
    List<ElectricVehicleUserDto> listByFrameNumber(ElectricVehicleUserDto electricVehicleUser);

    List<ElectricVehicleUserDto> pointList();

    List<ElectricVehicleUser> fandElectricVehicleUser();
}
