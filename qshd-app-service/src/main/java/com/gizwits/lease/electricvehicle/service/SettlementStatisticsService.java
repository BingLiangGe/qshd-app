package com.gizwits.lease.electricvehicle.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.electricvehicle.entity.SettlementStatistics;
import com.gizwits.lease.electricvehicle.entity.dto.RegressionStatisticsDto;



public interface SettlementStatisticsService extends IService<SettlementStatistics>{

    Page<RegressionStatisticsDto> countList(Pageable<SettlementStatistics> queryPageable);

    Page<RegressionStatisticsDto> countListByMonth(Pageable<RegressionStatisticsDto> queryPageable);
}
