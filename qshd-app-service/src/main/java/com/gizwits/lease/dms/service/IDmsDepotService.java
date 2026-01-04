package com.gizwits.lease.dms.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.device.dto.DepotDto;
import com.gizwits.lease.dms.device.entity.DmsDepot;

import java.util.List;

public interface IDmsDepotService extends IService<DmsDepot> {


    /**
     * 分页列表查询
     * @param queryPageable
     * @return
     */
    Page<DmsDepot> list(Pageable<DepotDto> queryPageable);

    /**
     * 根据代理商id查询仓库id
     * @param ascriptionId
     * @return
     */
    List<Integer> getDepotIdByAscriptionId(Integer ascriptionId, Integer type);
}
