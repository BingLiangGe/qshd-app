package com.gizwits.lease.order.dto;

import com.gizwits.lease.order.entity.OrderExtCabinet;
import io.swagger.annotations.ApiModelProperty;

public class OrderExtCabinetDto extends OrderExtCabinet {

    /**
     * 订单状态 @see com.gizwits.lease.constant.OrderStatus
     */
    @ApiModelProperty("订单状态")
    private Integer orderStatus;

    public Integer getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
    }
}
