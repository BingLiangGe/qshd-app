package com.gizwits.lease.stat.dao;

import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.stat.dto.StatUserDayDespositQueryDto;
import com.gizwits.lease.stat.dto.StatUserDayTimepackCardListDto;
import com.gizwits.lease.stat.entity.StatUserDayTimepackCard;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 每日月卡数据统计 Mapper 接口
 * </p>
 *
 * @author fuzball
 * @since 2019-03-22
 */
public interface StatUserDayTimepackCardDao extends BaseMapper<StatUserDayTimepackCard> {
    //获取指定城市的数据
    List<StatUserDayTimepackCardListDto> getStatUserDayTimepackCardListToCity(Pageable pageable, @Param("query") StatUserDayDespositQueryDto statUserDayDespositQueryDto);
}