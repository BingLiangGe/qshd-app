package com.gizwits.lease.stat.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.stat.dto.*;
import com.gizwits.lease.stat.entity.StatUserDayTimepack;
import com.baomidou.mybatisplus.service.IService;

import java.util.List;

/**
 * <p>
 * 每日用户租金收入统计 城市分账 服务类
 * </p>
 *
 * @author fuzball
 * @since 2019-01-29
 */
public interface StatUserDayTimepackService extends IService<StatUserDayTimepack> {
    /**
     * 每日用户租金收入统计分页 城市分账
     *
     * @param pageable
     * @return
     */
    Page<StatUserDayTimepackDto> getStatUserDayTimepackList(Pageable<StatUserDayTimepackQueryDto> pageable);
    //城市分账导出
    //Page<StatUserDayTimepack> getStatUserDayTimepackListExport(Pageable<StatUserDayTimepackQueryDto> pageable);

    /**
     * 查询在租用户
     * @param dto
     * @return
     */
    List<RentUserDto> getRentUserDate(StatRentUserDto dto);

}
