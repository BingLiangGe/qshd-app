package com.gizwits.lease.company.dto;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gizwits.boot.sys.entity.SysUser;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 财务租金
 * Created by for zsy on 2019/01/09.
 */
public class CompanyFinancialRentOrderDto {

    @JsonIgnore
    @NotNull
    private double fee;

    /**
     * 系统用户
     */
    private SysUser sysUser;
    /**
     * 企业ID
     */
    @NotNull
    private Integer companyId;

    private String province;

    private String city;
    private String orderNo;
    /**
     * 钱包类型
     */
    private Integer walletType;
    /**
     * 赠送金额
     */
    private Double discountMoney;

    public SysUser getSysUser() {
        return sysUser;
    }

    public void setSysUser(SysUser sysUser) {
        this.sysUser = sysUser;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }

    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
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

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Integer getWalletType() {
        return walletType;
    }

    public void setWalletType(Integer walletType) {
        this.walletType = walletType;
    }

    public Double getDiscountMoney() {
        return discountMoney;
    }

    public void setDiscountMoney(Double discountMoney) {
        this.discountMoney = discountMoney;
    }
}

