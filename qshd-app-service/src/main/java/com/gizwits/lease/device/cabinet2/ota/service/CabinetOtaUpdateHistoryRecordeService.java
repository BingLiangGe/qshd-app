package com.gizwits.lease.device.cabinet2.ota.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.cabinet2.ota.dto.Cabinet2UpdateHistoryQueryDto;
import com.gizwits.lease.device.cabinet2.ota.dto.CabinetOtaUpdateHistoryListDto;
import com.gizwits.lease.device.cabinet2.ota.entity.CabinetOtaUpdateHistoryRecorde;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 * 柜子升级的历史记录 服务类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-07-25
 */
public interface CabinetOtaUpdateHistoryRecordeService extends IService<CabinetOtaUpdateHistoryRecorde> {

    Page<CabinetOtaUpdateHistoryListDto> pageList(Pageable<Cabinet2UpdateHistoryQueryDto> pageable);

}
