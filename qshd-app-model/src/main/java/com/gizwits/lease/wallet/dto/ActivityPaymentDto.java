package com.gizwits.lease.wallet.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * 活动支付dto
 */
public class ActivityPaymentDto implements Serializable {
    /**押金单号*/
    private String chargeOrderNo;
    /**用户昵称*/
    private String nickName;
    /**手机号*/
    private String mobile;
    /**支付时间*/
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date  payTime;
    /**
     * 用户id
     */
    private Integer userId;

    /**
     * 操作金额
     */
    private Double fee;

    /**
     * 钱包类型 7 大神卡  9  99元现金券
     */
    private Integer walletType;


    /**
     *  支付类型的字符串   99元现金券  大神卡
     */
    private String paymentTypeStr;

    /** 活动开始时间，关联查询支付订单 */
    private String startTime;

    /** 活动结束时间，关联查询支付订单 */
    private String endTime;

    /**
     * 活动标识 (用于区分不同活动缴费记录)
     */
    private String identification;

    /**
     * 月卡天数
     */
    private Integer packageNums;

    public String getChargeOrderNo() {
        return chargeOrderNo;
    }

    public void setChargeOrderNo(String chargeOrderNo) {
        this.chargeOrderNo = chargeOrderNo;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public Date getPayTime() {
        return payTime;
    }

    public void setPayTime(Date payTime) {
        this.payTime = payTime;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Double getFee() {
        return fee;
    }

    public void setFee(Double fee) {
        this.fee = fee;
    }

    public String getPaymentTypeStr() {
        return paymentTypeStr;
    }

    public void setPaymentTypeStr(String paymentTypeStr) {
        this.paymentTypeStr = paymentTypeStr;
    }

    public Integer getWalletType() {
        return walletType;
    }

    public void setWalletType(Integer walletType) {
        this.walletType = walletType;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getIdentification() {
        return identification;
    }

    public void setIdentification(String identification) {
        this.identification = identification;
    }

    public Integer getPackageNums() {
        return packageNums;
    }

    public void setPackageNums(Integer packageNums) {
        this.packageNums = packageNums;
    }
}
