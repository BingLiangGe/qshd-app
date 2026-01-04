package com.gizwits.lease.coupon.dto;


import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * 优惠券模板查询返回
 */
public class CouponModelDto {


    /** 优惠券模板id */
    private Integer couponId;

    /**
     * 卷类型
     */
    private Integer type;

    /**
     * 活动名称
     */
    private String name;

    /** 发放数量 */
    private Integer grantNumber;

    /** 剩余数量 */
    private Integer surplusMumber;

    /** 优惠券总数量  */
    private Integer couponNumber;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date ctime;

    /** 开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date startTime;

    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date endTime;

    /** 优惠券模板状态 0, 进行中/正常 1, 待审核 2, 已结束 3, 已拒绝 4,待发布 5，已下架 */
    private Integer status;

    /** 发放条件  1 老带新； 2 客服奖励 */
    private Integer grantCondition;

    /** 面额 */
    private String denomination;

    /** 是否可赠送 0 可赠送；1 不可赠送 */
    private Integer giveType;

    public String getDenomination() {
        return denomination;
    }

    public void setDenomination(String denomination) {
        this.denomination = denomination;
    }

    public Integer getCouponId() {
        return couponId;
    }

    public void setCouponId(Integer couponID) {
        couponId = couponID;
    }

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

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public Integer getGrantNumber() {
        return grantNumber;
    }

    public void setGrantNumber(Integer grantNumber) {
        this.grantNumber = grantNumber;
    }

    public Integer getSurplusMumber() {
        return surplusMumber;
    }

    public void setSurplusMumber(Integer surplusMumber) {
        this.surplusMumber = surplusMumber;
    }

    public Integer getCouponNumber() {
        return couponNumber;
    }

    public void setCouponNumber(Integer couponNumber) {
        this.couponNumber = couponNumber;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getGrantCondition() {
        return grantCondition;
    }

    public void setGrantCondition(Integer grantCondition) {
        this.grantCondition = grantCondition;
    }

    public Integer getGiveType() {
        return giveType;
    }

    public void setGiveType(Integer giveType) {
        this.giveType = giveType;
    }
}
