package com.gizwits.lease.coupon.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * 邀请信息返回
 */
public class InviterInfoData {

    /** 类型 1 不显示  2 显示 （新用户/被邀请的用户） */
    private Integer type;

    /** 邀请人名字 */
    private String name;

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
