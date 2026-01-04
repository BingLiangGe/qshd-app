package com.gizwits.lease.electricvehicle.service.impl;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.electricvehicle.dao.RegressionStatisticsDao;
import com.gizwits.lease.electricvehicle.entity.RegressionStatistics;
import com.gizwits.lease.electricvehicle.entity.dto.RegressionStatisticsDto;
import com.gizwits.lease.electricvehicle.service.RegressionStatisticsService;
import com.gizwits.lease.util.DateUtil;
import com.gizwits.lease.util.PageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class RegressionStatisticsServiceImpl extends ServiceImpl<RegressionStatisticsDao,RegressionStatistics> implements RegressionStatisticsService {
    @Autowired
    private RegressionStatisticsDao regressionStatisticsDao;

    @Override
    public Page<RegressionStatistics> list(Pageable<RegressionStatisticsDto> queryPageable) {
        RegressionStatisticsDto regressionStatisticsDto = queryPageable.getQuery();
        Date month = regressionStatisticsDto.getMonth();
        if(month != null){
            regressionStatisticsDto.setMt(DateUtil.date2HumanText(month,"yyyy-MM"));
        }
        List<RegressionStatistics> list = regressionStatisticsDao.list(regressionStatisticsDto);
        return PageUtil.buildPageData(queryPageable, list, queryPageable.getTotal());
    }
}
