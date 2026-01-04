package com.gizwits.lease.dms.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.device.dto.BatteryForQueryDto;
import com.gizwits.lease.dms.device.dto.DmsUserBindCabinetDto;
import com.gizwits.lease.dms.device.entity.DmsBattery;
import com.gizwits.lease.dms.user.entity.DmsUserBindCabinet;
import com.baomidou.mybatisplus.service.IService;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-19
 */
public interface IDmsUserBindCabinetService extends IService<DmsUserBindCabinet> {

    public List<DmsUserBindCabinet> getUserBindCabinetRecordByUserId(Integer userId);

    public DmsUserBindCabinet getUserBindCabinetRecordByCabinetSno(String CabinetSno);

    public DmsUserBindCabinet getUserBindCabinetRecordByCabinetMac(String cabinetMac);

    boolean unBindCabinetByUserId(Integer userId);

    Page<DmsUserBindCabinetDto> myCabinet(Pageable<DmsUserBindCabinetDto> pageable);

}
