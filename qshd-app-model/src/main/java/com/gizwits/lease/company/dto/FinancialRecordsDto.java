package com.gizwits.lease.company.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * 财务记录
 * Created by zsy on 2019/01/11.
 */
public class FinancialRecordsDto implements Serializable {

    /**
     *  订单号
     */
    private String chargeOrderNo;
    /**
     * 企业名称
     */
    private String username;
    /**
     * 订单类型  8,财务充值租金;9,财务充值保证金;
     */
    private Integer payType;
    /**
     * 操作金额
     */
    private Double fee;
    /**
     * 操作时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date sysUtime;
    /**
     * 操作账号
     */
    private String sysUserName;
    /**
     * 状态 -1 已撤销 5 订单完成
     */
    private Integer status;

    /**
     * 赠送金额
     */
    private Double discountMoney;

    public String getUsername() {
        return username;
    }

    public void setUsername(String userName) {
        this.username = userName;
    }

    public Integer getPayType() {
        return payType;
    }

    public void setPayType(Integer payType) {
        this.payType = payType;
    }

    public Double getFee() {
        return fee;
    }

    public void setFee(Double fee) {
        this.fee = fee;
    }

    public Date getSysUtime() {
        return sysUtime;
    }

    public void setSysUtime(Date sysUtime) {
        this.sysUtime = sysUtime;
    }

    public String getSysUserName() {
        return sysUserName;
    }

    public void setSysUserName(String sysUserName) {
        this.sysUserName = sysUserName;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getChargeOrderNo() {
        return chargeOrderNo;
    }

    public void setChargeOrderNo(String chargeOrderNo) {
        this.chargeOrderNo = chargeOrderNo;
    }

    public Double getDiscountMoney() {
        return discountMoney;
    }

    public void setDiscountMoney(Double discountMoney) {
        this.discountMoney = discountMoney;
    }
}
