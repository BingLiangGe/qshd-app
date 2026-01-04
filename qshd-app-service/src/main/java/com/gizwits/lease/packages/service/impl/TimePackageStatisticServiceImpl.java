package com.gizwits.lease.packages.service.impl;


import com.baomidou.mybatisplus.enums.SqlLike;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.packages.dao.TimePackageStatisticDao;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.entity.TimePackageStatistic;
import com.gizwits.lease.packages.service.TimePackageStatisticService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * <p>
 * 包时套餐订数据统计 服务实现类
 * </p>
 *
 * @author zsy
 * @since 2018-12-17
 */
@Service
@Slf4j
public class TimePackageStatisticServiceImpl extends ServiceImpl<TimePackageStatisticDao, TimePackageStatistic> implements TimePackageStatisticService {

    @Autowired
    private TimePackageStatisticDao timePackageStatisticDao;

    @Override
    public TimePackageStatistic getTimePackageStatisticByData(String dataStr) {
        EntityWrapper<TimePackageStatistic> wrapper = new EntityWrapper<TimePackageStatistic>();
        wrapper.like("ctime",dataStr, SqlLike.RIGHT);
        return selectOne(wrapper);
    }

    @Override
    public TimePackageStatistic getNewTimePackageStatistic() {
        return timePackageStatisticDao.getNewTimePackageStatistic();
    }
}
