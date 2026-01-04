package com.gizwits.lease.order.service;

import com.gizwits.lease.order.dto.OrderExtCabinetDto;
import com.gizwits.lease.order.entity.OrderExtCabinet;
import com.baomidou.mybatisplus.service.IService;

import java.util.List;

/**
 * <p>
 * 订单的电池柜扩展信息 服务类
 * </p>
 *
 * @author 
 * @since 2018-04-24
 */
public interface OrderExtCabinetService extends IService<OrderExtCabinet> {

    /**
     * 查询电池的最新的订单
     */
    OrderExtCabinetDto getLastOrderOfBattery(String batterySno);

    OrderExtCabinet getOrderExtCabinetByOrderNo(String orderNo);

    /**
     * 获取电池bar_code
     * @return
     */
    List<OrderExtCabinet> getBarCode();



}
