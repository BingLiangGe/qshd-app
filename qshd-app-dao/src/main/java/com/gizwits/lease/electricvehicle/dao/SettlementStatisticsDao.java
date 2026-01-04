package com.gizwits.lease.electricvehicle.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.electricvehicle.entity.SettlementStatistics;
import com.gizwits.lease.electricvehicle.entity.dto.RegressionStatisticsDto;

import java.util.List;

public interface SettlementStatisticsDao extends BaseMapper<SettlementStatistics> {

    List<SettlementStatistics> countList();

    List<SettlementStatistics> listBymt(RegressionStatisticsDto regressionStatisticsDto);

}
