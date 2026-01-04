package com.gizwits.lease.packages.service;

import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.packages.entity.TimePackageStatistic;

import java.util.List;


/**
 * <p>
 * 包时套餐数据统计 服务类
 * </p>
 *
 * @author zsy
 * @since 2018-12-17
 */
public interface TimePackageStatisticService extends IService<TimePackageStatistic> {

    /**
     * 根据创建时间模糊查询 TimePackageStatistic
     * @param dataStr
     * @return
     */
    TimePackageStatistic getTimePackageStatisticByData(String dataStr);

    /**
     * 获取最新的一条数据统计
     * @param
     * @return
     */
    TimePackageStatistic getNewTimePackageStatistic();



}
