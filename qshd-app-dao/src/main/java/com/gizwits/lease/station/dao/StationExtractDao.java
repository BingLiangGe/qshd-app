package com.gizwits.lease.station.dao;

import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.notice.dto.NoticePageDto;
import com.gizwits.lease.notice.dto.NoticePageQueryDto;
import com.gizwits.lease.station.dto.StationExtractDto;
import com.gizwits.lease.station.dto.StationUserQueryDto;
import com.gizwits.lease.station.dto.StationmasterExtractDto;
import com.gizwits.lease.station.entity.StationExtract;
import com.baomidou.mybatisplus.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
  *  Mapper 接口
 * </p>
 *
 * @author zsy
 * @since 2019-06-03
 */
public interface StationExtractDao extends BaseMapper<StationExtract> {

    List<StationmasterExtractDto> stationmasterExtractList(Pageable<StationUserQueryDto> pageable, StationUserQueryDto dto);

    /**
     * 站长提现分页
     * @param pageable
     * @param stationUserQueryDto
     * @return
     */
    List<StationExtractDto> list(Pageable<StationUserQueryDto> pageable, StationUserQueryDto stationUserQueryDto);

}