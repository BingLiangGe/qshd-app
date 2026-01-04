package com.gizwits.lease.install.dao;

import com.baomidou.mybatisplus.plugins.pagination.Pagination;
import com.gizwits.lease.install.dto.InstallFeeOrderListDto;
import com.gizwits.lease.install.dto.InstallFeeOrderQueryDto;
import com.gizwits.lease.install.entity.InstallFeeOrder;
import com.baomidou.mybatisplus.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
  * 初装费订单 Mapper 接口
 * </p>
 *
 * @author Joke
 * @since 2018-04-16
 */
public interface InstallFeeOrderDao extends BaseMapper<InstallFeeOrder> {
	List<InstallFeeOrderListDto> list(Pagination page, InstallFeeOrderQueryDto dto);
}