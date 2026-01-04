package com.gizwits.lease.cabinet2warning.service;

import com.gizwits.lease.cabinet2warning.dto.CabinetWarningDto;
import com.gizwits.lease.cabinet2warning.entity.Cabinet2Warning;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 * 2.0 柜子预警 服务类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-05-23
 */
public interface Cabinet2WarningService extends IService<Cabinet2Warning> {

    boolean saveCabinetWaningReport(CabinetWarningDto cabinetWarningDto);
	
}
