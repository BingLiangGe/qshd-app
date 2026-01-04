package com.gizwits.lease.dms.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.dms.device.dto.DepotDto;
import com.gizwits.lease.dms.device.entity.DmsDepot;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DmsDepotMapper extends BaseMapper<DmsDepot> {


    List<DmsDepot> list(DepotDto depotDto);

    List<Integer> getDepotById(@Param("ascriptionId") Integer ascriptionId, @Param("type") Integer type);

}
