package com.gizwits.lease.dms.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.device.dto.*;
import com.gizwits.lease.dms.device.entity.DmsOutStock;

import java.util.List;

/**
 * 出库业务接口
 */
public interface IDmsOutStockService extends IService<DmsOutStock> {
    /**
     * 扫码出库or选码出库
     * @param outSockDto
     * @return
     */
    List<ScanBatteryResultDto> outSock(OutSockDto outSockDto);


    /**
     * 分页
     * @param pageable
     * @return
     */
    Page<OutSockReturnDto> pageList(Pageable<OutSockDto> pageable);

}
