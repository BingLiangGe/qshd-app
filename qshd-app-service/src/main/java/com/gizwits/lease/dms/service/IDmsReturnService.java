package com.gizwits.lease.dms.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.device.dto.*;
import com.gizwits.lease.dms.device.entity.DmsReturn;

import java.util.List;

/**
 *退货管理业务接口
 */
public interface IDmsReturnService extends IService<DmsReturn> {

    /**
     * 添加退货
     * @param returnDto
     * @return
     */
    List<ScanBatteryResultDto> createReturns(ReturnDto returnDto);

    /**
     * 分页列表
     * @param pageable
     * @return
     */
    Page<ReturnDto> pageList(Pageable<ReturnQueryDto> pageable);

    /**
     * 确认退货
     * @param returnDto
     * @return
     */
    boolean confirmReturn(ReturnDto returnDto);
}
