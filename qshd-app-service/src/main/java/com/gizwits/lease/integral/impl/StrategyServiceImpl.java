package com.gizwits.lease.integral.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.integral.StrategyService;
import com.gizwits.lease.integral.dao.StrategyDao;
import com.gizwits.lease.integral.dto.StrategyQueryDto;
import com.gizwits.lease.integral.entity.Strategy;
import com.gizwits.lease.util.PageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 积分策略实现类
 */
@Service
public class StrategyServiceImpl extends ServiceImpl<StrategyDao,Strategy> implements StrategyService {

    @Autowired
    StrategyDao strategyDao;

    @Override
    public Page<Strategy> pageList(Pageable<StrategyQueryDto> pageable) {
        EntityWrapper<Strategy> strategyEntityWrapper = new EntityWrapper<>();
        List<Strategy> list = strategyDao.selectList(strategyEntityWrapper);
        return PageUtil.buildPageData(pageable,list,list.size());
    }
}
