package com.gizwits.lease.user.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.device.dto.DmsReceiveQueryDto;
import com.gizwits.lease.dms.device.dto.DmsReceiveReturnDto;
import com.gizwits.lease.user.dto.CapitalFlowDto;
import com.gizwits.lease.user.dto.CapitalFlowExportDto;
import com.gizwits.lease.user.entity.CapitalFlow;

import java.util.List;

/**
 * 资金流水实现接口
 */
public interface CapitalFlowService extends IService<CapitalFlow> {

    Page<CapitalFlowExportDto> pageList(Pageable<CapitalFlowDto> pageable);

    //的到每月的统计数据
    Page<CapitalFlowDto> ledgerlist(Pageable<CapitalFlowDto> pageable)
;
}
