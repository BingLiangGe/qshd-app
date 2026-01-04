package com.gizwits.lease.dms.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.dms.device.dto.PlanQueryDto;
import com.gizwits.lease.dms.device.dto.PlanReturnDto;
import com.gizwits.lease.dms.device.entity.DmsPlan;

import java.util.List;

public interface DmsPlanMapper extends BaseMapper<DmsPlan> {

    /**
     * 列表查询
     * @param planQueryDto
     * @return
     */
    List<PlanReturnDto> list(PlanQueryDto planQueryDto);


}
