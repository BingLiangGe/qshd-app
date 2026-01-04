package com.gizwits.lease.electricvehicle.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.electricvehicle.entity.ElectricVehicle;
import com.gizwits.lease.electricvehicle.entity.ElectricVehicleUser;
import com.gizwits.lease.electricvehicle.entity.dto.ElectricVehicleUserDto;
import com.gizwits.lease.electricvehicle.entity.vo.ElectricVehicleUserListVo;
import com.gizwits.lease.electricvehicle.entity.vo.ElectricVehicleUserVo;
import com.gizwits.lease.xls.bean.DataImportResult;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * 车辆人员关联逻辑
 */
public interface ElectricVehicleUserService extends IService<ElectricVehicleUser> {

    /**
     * 分页列表查询
     * @param queryPageable
     * @return
     */
    Page<ElectricVehicleUserListVo> list(Pageable<ElectricVehicleUserDto> queryPageable);


    /**
     * 导入车辆
     * @param is
     * @return
     * @throws IOException
     * @throws InvalidFormatException
     */
    DataImportResult importVehicle(InputStream is) throws IOException, InvalidFormatException;



    /**
     * 车辆绑定使用列表
     * @param queryPageable
     * @return
     */
    Page<ElectricVehicleUserDto> listByFrameNumber(Pageable<ElectricVehicleUserDto> queryPageable);

    List<ElectricVehicleUser> fandElectricVehicleUser();



}
