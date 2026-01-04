package com.gizwits.lease.company.dto;
import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 企业租金订单
 * Created by fzr on 2018/9/25.
 */
public class CompanyRentOrderDto {

    @JsonIgnore
    @NotNull
    private BigDecimal fee;

    /***
     * 用户id
     */
    @NotNull
    private Integer userId;
    /**
     * 企业ID
     */
    @NotNull
    private Integer companyId;

    private String province;

    private String city;
    private String orderNo;
    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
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

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }
}

