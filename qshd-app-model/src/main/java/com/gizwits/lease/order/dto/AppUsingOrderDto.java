package com.gizwits.lease.order.dto;

import javax.validation.constraints.NotNull;

/**
 * Created by zhl on 2017/9/12.
 */
public class AppUsingOrderDto {

    private String sno;
    @NotNull
    private String orderNo;

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }
}
