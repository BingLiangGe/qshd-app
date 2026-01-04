package com.gizwits.lease.packages.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;

import com.gizwits.lease.packages.entity.TimePackageStatistic;


/**
 * <p>
  * 包时套餐数据统计 Mapper 接口
 * </p>
 *
 * @author zsy
 * @since 2018-12-17
 */
public interface TimePackageStatisticDao extends BaseMapper<TimePackageStatistic> {


    /**
     * 获取最新的一一条统计数据
     * @return
     */
    TimePackageStatistic getNewTimePackageStatistic();

}