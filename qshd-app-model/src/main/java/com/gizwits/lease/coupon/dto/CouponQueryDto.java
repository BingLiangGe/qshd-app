package com.gizwits.lease.coupon.dto;


import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * 优惠券模板查询
 */
public class CouponQueryDto {

    /** 优惠券模板id */
    private Integer CouponId;

    /**
     * 活动名称
     */
    private String name;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date beginTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date endTime;

    /** 优惠券模板状态 0, 进行中/正常 1, 待审核 2, 已结束 3, 已拒绝 4,待发布 5，已下架 */
    private Integer status;

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getCouponId() {
        return CouponId;
    }

    public void setCouponId(Integer couponID) {
        CouponId = couponID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Date getBeginTime() {
        return beginTime;
    }

    public void setBeginTime(Date beginTime) {
        this.beginTime = beginTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }
}
