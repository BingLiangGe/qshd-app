package com.gizwits.lease.flow.dao;

import com.gizwits.lease.flow.entity.AgentBillDetail;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.packages.dto.TimePackageDto;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * <p>
  *  Mapper 接口
 * </p>
 *
 * @author zsy
 * @since 2019-09-19
 */
public interface AgentBillDetailDao extends BaseMapper<AgentBillDetail> {

    /**
     * 今日个人收入
     * @param city
     * @param time
     * @return
     */
    TimePackageDto todaySumBillIncome(@Param("city") String city, @Param("time") String time);

    Double getMonthBillIncome(@Param("city") String city, @Param("time") String time);

    int updateAgentBill(@Param("city")String city,  @Param("ctime")Date ctime,  @Param("agentId")Integer agentId);


}