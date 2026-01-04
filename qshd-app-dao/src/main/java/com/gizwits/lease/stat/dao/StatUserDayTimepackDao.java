package com.gizwits.lease.stat.dao;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.stat.dto.StatUserDayTimepackDto;
import com.gizwits.lease.stat.dto.StatUserDayTimepackListDto;
import com.gizwits.lease.stat.dto.StatUserDayTimepackQueryDto;
import com.gizwits.lease.stat.entity.StatUserDayTimepack;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 每日用户租金收入统计 城市分账 Mapper 接口
 * </p>
 *
 * @author fuzball
 * @since 2019-01-29
 */
public interface StatUserDayTimepackDao extends BaseMapper<StatUserDayTimepack> {
    //获取每天用户月租收入
    List<StatUserDayTimepackListDto> getEreryDayUserTimepack();

    List<StatUserDayTimepackDto> getStatUserDayTimepackList(Pageable pageable, @Param("query") StatUserDayTimepackQueryDto queryDto);
}