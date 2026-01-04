package com.gizwits.lease.sharebenefit.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * @author jw
 * @date 2020/4/28 18:17
 * @description
 */
public class ShareBenefitRecordQueryDto {

    /**
     * 订单单号
     */
    private String chargeOrderNo;

    /**
     * 分润账单时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date dealTimeBegin;

    /**
     * 分润账单时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date dealTimeEnd;

    /**
     * 订单类型 1 自费 2 企业代缴
     */
    private Integer orderType;
    /**
     * 分润类型 0 未分润 1 已分润 2 退还分润
     */
    private Integer type;

    /**
     * 站长ID
     */
    private Integer stationUserId;

    /**
     * 用户id
     */
    private Integer userId;

    public String getChargeOrderNo() {
        return chargeOrderNo;
    }

    public void setChargeOrderNo(String chargeOrderNo) {
        this.chargeOrderNo = chargeOrderNo;
    }

    public Integer getOrderType() {
        return orderType;
    }

    public void setOrderType(Integer orderType) {
        this.orderType = orderType;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getStationUserId() {
        return stationUserId;
    }

    public void setStationUserId(Integer stationUserId) {
        this.stationUserId = stationUserId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Date getDealTimeBegin() {
        return dealTimeBegin;
    }

    public void setDealTimeBegin(Date dealTimeBegin) {
        this.dealTimeBegin = dealTimeBegin;
    }

    public Date getDealTimeEnd() {
        return dealTimeEnd;
    }

    public void setDealTimeEnd(Date dealTimeEnd) {
        this.dealTimeEnd = dealTimeEnd;
    }
}
