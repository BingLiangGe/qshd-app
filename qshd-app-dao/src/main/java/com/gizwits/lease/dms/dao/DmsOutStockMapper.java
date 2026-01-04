package com.gizwits.lease.dms.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.dms.device.dto.OutSockDto;
import com.gizwits.lease.dms.device.dto.OutSockReturnDto;
import com.gizwits.lease.dms.device.entity.DmsOutStock;

import java.util.List;

/**
 * 出库数据访问Dao
 */
public interface DmsOutStockMapper extends BaseMapper<DmsOutStock> {

    /**
     * 出库集合
     * @param outSockDto
     * @return
     */
    List<OutSockReturnDto> pageList(OutSockDto outSockDto);

}
