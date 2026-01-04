package com.gizwits.lease.company.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * 企业员工押金列表dto
 * Created by fzr on 2018/9/20.
 */
public class CompanyUserDepositListDto implements Serializable {

    private Integer userID;
    /**用户昵称*/
    private String nickName;
    private String openId;
    private String avatar;

    private Integer companyId;
    private String companyName;
    /**手机号*/
    private String mobile;
    /**加入时间*/
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date  jointime;
    /**支付方式*/
    private String payType;
    /**押金金额*/
    private Double money;
    /**押金单状态*/
    private Integer status;
    private String province;
    private String city;
    private String remark;

    /**钱包名称*/
    private String walletName;
    /**钱包类型*/
    private Integer walletType;
    /**钱包金额*/
    private Double userWalletMoney;
    /**
     * 性别: 1,男; 2,女; 0,未知
     */
    private Integer gender;
    private String chargeOrderNo;
    /** 是否有使用中订单 0 没有， 4 有 */
    private Integer useOrderType;

    public Integer getUseOrderType() {
        return useOrderType;
    }

    public void setUseOrderType(Integer useOrderType) {
        this.useOrderType = useOrderType;
    }

    public String getNickName() {return nickName;}

    public void setNickName(String nickName) {this.nickName = nickName;}

    public String getMobile() {return mobile;}

    public void setMobile(String mobile) {this.mobile = mobile;}

    public String getPayType() {return payType;}

    public void setPayType(String payType) {this.payType = payType;}

    public Double getMoney() {return money;}

    public void setMoney(Double money) {this.money = money;}

    public Integer getStatus() { return status; }

    public void setStatus(Integer status) { this.status = status; }


    public Integer getUserID() {
        return userID;
    }

    public void setUserID(Integer userID) {
        this.userID = userID;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Date getJointime() {
        return jointime;
    }

    public void setJointime(Date jointime) {
        this.jointime = jointime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getWalletName() {
        return walletName;
    }

    public void setWalletName(String walletName) {
        this.walletName = walletName;
    }

    public Integer getWalletType() {
        return walletType;
    }

    public void setWalletType(Integer walletType) {
        this.walletType = walletType;
    }

    public Double getUserWalletMoney() {
        return userWalletMoney;
    }

    public void setUserWalletMoney(Double userWalletMoney) {
        this.userWalletMoney = userWalletMoney;
    }

    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public String getChargeOrderNo() {
        return chargeOrderNo;
    }

    public void setChargeOrderNo(String chargeOrderNo) {
        this.chargeOrderNo = chargeOrderNo;
    }

    public String getOpenId() {
        return openId;
    }

    public void setOpenId(String openId) {
        this.openId = openId;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }
}
