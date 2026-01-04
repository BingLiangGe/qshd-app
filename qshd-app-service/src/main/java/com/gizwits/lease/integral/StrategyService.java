package com.gizwits.lease.integral;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.integral.dto.StrategyQueryDto;
import com.gizwits.lease.integral.entity.Strategy;

public interface StrategyService extends IService<Strategy> {

    Page<Strategy> pageList(Pageable<StrategyQueryDto> pageable);


}
