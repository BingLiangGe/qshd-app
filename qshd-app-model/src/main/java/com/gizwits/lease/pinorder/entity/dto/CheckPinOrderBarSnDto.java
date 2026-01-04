package com.gizwits.lease.pinorder.entity.dto;

import io.swagger.models.auth.In;

import java.io.Serializable;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.pinorder.entity.dto
 * @Author: Micheal.chen
 * @CreateTime: 2018-12-10 14:36
 * @Description: ${Description}
 */
public class CheckPinOrderBarSnDto implements Serializable {
    private String orderNo;
    private String  barSn;
    private Integer isUncheck;//0 校验 1 不需要校验

    public void setBarSn(String barSn) {
        this.barSn = barSn;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getBarSn() {
        return barSn;
    }

    public String getOrderNo() {
        return orderNo;
    }


    public void setIsUncheck(Integer isUncheck) {
        this.isUncheck = isUncheck;
    }

    public Integer getIsUncheck() {
        return isUncheck;
    }
}
