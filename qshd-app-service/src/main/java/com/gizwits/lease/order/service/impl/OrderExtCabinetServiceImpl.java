package com.gizwits.lease.order.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.lease.order.dto.OrderExtCabinetDto;
import com.gizwits.lease.order.entity.OrderExtCabinet;
import com.gizwits.lease.order.dao.OrderExtCabinetDao;
import com.gizwits.lease.order.service.OrderExtCabinetService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 订单的电池柜扩展信息 服务实现类
 * </p>
 *
 * @author 
 * @since 2018-04-24
 */
@Service
public class OrderExtCabinetServiceImpl extends ServiceImpl<OrderExtCabinetDao, OrderExtCabinet> implements OrderExtCabinetService {

    @Autowired
    private OrderExtCabinetDao orderExtCabinetDao;

    @Override
    public OrderExtCabinetDto getLastOrderOfBattery(String sn) {
        return orderExtCabinetDao.selectLastOrderByBatteryBarCode(sn);
    }

    @Override
    public OrderExtCabinet getOrderExtCabinetByOrderNo(String orderNo) {
        EntityWrapper<OrderExtCabinet> orderExtCabinetEntityWrapper = new EntityWrapper<>();
        orderExtCabinetEntityWrapper.eq("order_no",orderNo);
        OrderExtCabinet orderExtCabinet= selectOne(orderExtCabinetEntityWrapper);
        return orderExtCabinet;
    }

    @Override
    public List<OrderExtCabinet> getBarCode() {
        return orderExtCabinetDao.getBarCode();
    }


}
