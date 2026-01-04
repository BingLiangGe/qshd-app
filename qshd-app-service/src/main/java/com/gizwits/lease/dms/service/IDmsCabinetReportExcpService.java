package com.gizwits.lease.dms.service;

import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.dms.device.dto.UnableToReadSnCabinetListDto;
import com.gizwits.lease.dms.device.dto.UnableToReadSnQueryDto;
import com.gizwits.lease.dms.device.entity.DmsCabinetReportExcp;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-25
 */
public interface IDmsCabinetReportExcpService extends IService<DmsCabinetReportExcp> {

    DmsCabinetReportExcp getCurrentDayReoprtNullBarCode(String cabinetMac,Integer door);


}
