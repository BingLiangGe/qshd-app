package com.gizwits.lease.order.dto;


import org.hibernate.validator.constraints.NotEmpty;

/**
 * Created by zsy on 2019/7/11.
 */
public class OrderOperationDto {
    /** 订单号 */
    @NotEmpty
    private String orderNo;
    /** 原因 */
    @NotEmpty
    private String reason;

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
