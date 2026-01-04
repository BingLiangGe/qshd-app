package com.gizwits.lease.pinorder.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.order.dto.OrderBaseListDto;
import com.gizwits.lease.order.dto.OrderQueryDto;
import com.gizwits.lease.pinorder.entity.CabinetPinOrder;
import com.gizwits.lease.pinorder.entity.dto.PinOrderListPageDto;
import com.gizwits.lease.pinorder.entity.dto.PinOrderQueryDto;

import java.util.List;

/**
 * <p>
  *  Mapper 接口
 * </p>
 *
 * @author micheal
 * @since 2018-12-05
 */
public interface CabinetPinOrderDao extends BaseMapper<CabinetPinOrder> {

    List<PinOrderListPageDto> listPage(PinOrderQueryDto orderQueryDto);

    Integer getPinkeyOrderTotalSize(PinOrderQueryDto orderQueryDto);

}