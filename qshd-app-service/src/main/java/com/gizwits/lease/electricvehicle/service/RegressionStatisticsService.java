package com.gizwits.lease.electricvehicle.service;


import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.electricvehicle.entity.RegressionStatistics;
import com.gizwits.lease.electricvehicle.entity.dto.RegressionStatisticsDto;

/**
 * 返点记录业务接口
 */
public interface RegressionStatisticsService  extends IService<RegressionStatistics> {

    Page<RegressionStatistics> list(Pageable<RegressionStatisticsDto> queryPageable);

}
