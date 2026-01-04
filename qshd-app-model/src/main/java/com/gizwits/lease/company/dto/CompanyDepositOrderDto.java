package com.gizwits.lease.company.dto;

import java.math.BigDecimal;

/**
 * 创建企业押金订单
 * Created by fzr on 2018/9/25.
 */
public class CompanyDepositOrderDto {

    private Integer companyId;

    private Integer userId;

     private BigDecimal money;

     private String province;

     private String city;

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

    public BigDecimal getMoney() {
        return money;
    }

    public void setMoney(BigDecimal money) {
        this.money = money;
    }

    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }
}
