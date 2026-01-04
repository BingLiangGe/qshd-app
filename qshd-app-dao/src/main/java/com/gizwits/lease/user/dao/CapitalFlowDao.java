package com.gizwits.lease.user.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.user.entity.CapitalFlow;

import java.util.List;

/**
 * 资金流水Dao
 */
public interface CapitalFlowDao extends BaseMapper<CapitalFlow> {

    /**
     * 的到所有月份
     * @return
     */
    List<String> findByCtime();

    /**
     * 统计用户累计逾期金额
     * @param userId
     * @return
     */
    double findUserOverdueTotal(Integer userId);

}
