package com.gizwits.lease.wallet.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.io.Serializable;
import java.util.Date;

/**
 * 押金列表dto
 * Created by yinhui on 2017/8/25.
 */
public class DepositListDto implements Serializable {
    /**押金单号*/
    private String chargeOrderNo;
    /**用户昵称*/
    private String nickName;
    /**手机号*/
    private String mobile;
    /**支付时间*/
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date  payTime;
    /**支付方式*/
    private String payType;
    /**押金金额*/
    private Double money;
    /**押金单状态*/
    private Integer status;
    private String statusDesc;

    /**
     * 用户id
     */
    private Integer userId;

    private String remake;
    private String resultCode;
    private String reason;


    /** 退款时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date refundTime;

    /**
     * 能否退款，默认为1 true 可退款，不可退款标识为 0 false
     */
    private Boolean isrefund;

    /**
     * 优惠券ID
     */
    private Integer couponId;

    /** 服务类型 0 单电  1 双电 */
    private Object serviceType;
    /**
     * 美团订单号
     */
    private String mtTradeNo;

    /** 退款金额 */
    private Double refundFee;

    /** 逾期天数 */
    private Integer overdueDay;

    public Integer getCouponId() {
        return couponId;
    }

    public void setCouponId(Integer couponId) {
        this.couponId = couponId;
    }

    public Boolean getIsrefund() {
        return isrefund;
    }

    public void setIsrefund(Boolean isrefund) {
        this.isrefund = isrefund;
    }


    public Date getRefundTime() {
        return refundTime;
    }

    public void setRefundTime(Date refundTime) {
        this.refundTime = refundTime;
    }

    public String getChargeOrderNo() {return chargeOrderNo;}

    public void setChargeOrderNo(String chargeOrderNo) {this.chargeOrderNo = chargeOrderNo;}

    public String getNickName() {return nickName;}

    public void setNickName(String nickName) {this.nickName = nickName;}

    public String getMobile() {return mobile;}

    public void setMobile(String mobile) {this.mobile = mobile;}

    public Date getPayTime() {return payTime;}

    public void setPayTime(Date payTime) {this.payTime = payTime;}

    public String getPayType() {return payType;}

    public void setPayType(String payType) {this.payType = payType;}

    public Double getMoney() {return money;}

    public void setMoney(Double money) {this.money = money;}

    public Integer getStatus() { return status; }

    public void setStatus(Integer status) { this.status = status; }

    public String getStatusDesc() { return statusDesc; }

    public void setStatusDesc(String statusDesc) { this.statusDesc = statusDesc; }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getRemake() {
        return remake;
    }

    public void setRemake(String remake) {
        this.remake = remake;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getResultCode() {
        return resultCode;
    }

    public void setResultCode(String resultCode) {
        this.resultCode = resultCode;
    }

    public Object getServiceType() {
        return serviceType;
    }

    public void setServiceType(Object serviceType) {
        this.serviceType = serviceType;
    }

    public String getMtTradeNo() {
        return mtTradeNo;
    }

    public void setMtTradeNo(String mtTradeNo) {
        this.mtTradeNo = mtTradeNo;
    }

    public Double getRefundFee() {
        return refundFee;
    }

    public void setRefundFee(Double refundFee) {
        this.refundFee = refundFee;
    }

    public Integer getOverdueDay() {
        return overdueDay;
    }

    public void setOverdueDay(Integer overdueDay) {
        this.overdueDay = overdueDay;
    }
}
