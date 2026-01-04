package com.gizwits.lease.dms.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.device.dto.PlanQueryDto;
import com.gizwits.lease.dms.device.dto.PlanReturnDto;
import com.gizwits.lease.dms.device.entity.DmsPlan;

/**
 * Dms 采购计划服务类接口
 */
public interface IDmsPlanService extends IService<DmsPlan> {

    /**
     * 分页列表查询
     * @param queryPageable
     * @return
     */
    Page<PlanReturnDto> list(Pageable<PlanQueryDto> queryPageable);

}
