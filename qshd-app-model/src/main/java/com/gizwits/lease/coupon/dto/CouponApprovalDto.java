package com.gizwits.lease.coupon.dto;


import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * 优惠券模板审批查询返回
 */
public class CouponApprovalDto {


    /** 优惠券模板id */
    private Integer CouponId;

    /**
     * 卷类型
     */
    private Integer type;

    /**
     * 活动名称
     */
    private String name;

    /** 面额： 优惠券 num + unit  显示：XXX天/XXX元 */
    private String denomination;

    /** 折算单价 */
    private Double unitPrice;

    /** 发放开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date  grantStartTime;

    /** 发放结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date grantEndTime;

    /** 活动天数 */
    private Integer activityDays;

    /** 发放数量 */
    private Integer grantNumber;

    /** 总成本 */
    private Double totalCost;

    /** 优惠券模板状态 0, 进行中/正常 1, 待审核 2, 已结束 3, 已拒绝 4,待发布 5，已下架 */
    private Integer status;

    /** 单日成本 */
    private Double oneDayCost;

    /** 每人限领 */
    private Integer peopleLimitNumber;

    /**
     * 城市
     */
    private String city;

    /**
     * 省份
     */
    private String province;

    /** 财务审核拒绝原因 */
    private String refuseReason;

    /**
     * 能否退款，默认为1 true 可退款，不可退款标识为 0 false
     */
    private Boolean isrefund;

    public Boolean getIsrefund() {
        return isrefund;
    }

    public void setIsrefund(Boolean isrefund) {
        this.isrefund = isrefund;
    }

    public Integer getCouponId() {
        return CouponId;
    }

    public void setCouponId(Integer couponId) {
        CouponId = couponId;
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

    public String getDenomination() {
        return denomination;
    }

    public void setDenomination(String denomination) {
        this.denomination = denomination;
    }

    public Double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(Double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public Date getGrantStartTime() {
        return grantStartTime;
    }

    public void setGrantStartTime(Date grantStartTime) {
        this.grantStartTime = grantStartTime;
    }

    public Date getGrantEndTime() {
        return grantEndTime;
    }

    public void setGrantEndTime(Date grantEndTime) {
        this.grantEndTime = grantEndTime;
    }

    public Integer getActivityDays() {
        return activityDays;
    }

    public void setActivityDays(Integer activityDays) {
        this.activityDays = activityDays;
    }

    public Integer getGrantNumber() {
        return grantNumber;
    }

    public void setGrantNumber(Integer grantNumber) {
        this.grantNumber = grantNumber;
    }

    public Double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(Double totalCost) {
        this.totalCost = totalCost;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Double getOneDayCost() {
        return oneDayCost;
    }

    public void setOneDayCost(Double oneDayCost) {
        this.oneDayCost = oneDayCost;
    }

    public Integer getPeopleLimitNumber() {
        return peopleLimitNumber;
    }

    public void setPeopleLimitNumber(Integer peopleLimitNumber) {
        this.peopleLimitNumber = peopleLimitNumber;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getRefuseReason() {
        return refuseReason;
    }

    public void setRefuseReason(String refuseReason) {
        this.refuseReason = refuseReason;
    }
}
