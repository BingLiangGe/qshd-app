package com.gizwits.lease.station.dao;

import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.station.dto.StationUserAmountDetailDto;
import com.gizwits.lease.station.dto.StationUserAmountDetailQueryDto;
import com.gizwits.lease.station.entity.StationUser;
import com.baomidou.mybatisplus.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
  * 站长用户表 Mapper 接口
 * </p>
 *
 * @author zsy
 * @since 2019-05-24
 */
public interface StationUserDao extends BaseMapper<StationUser> {

    /**
     * 金额明细分页
     * @param pageable
     * @param dto
     * @return
     */
    List<StationUserAmountDetailDto> pageList(Pageable<StationUserAmountDetailQueryDto> pageable, StationUserAmountDetailQueryDto dto);

}