package com.gizwits.lease.company.dto;
import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.validation.constraints.NotNull;

/**
 * 企业充值订单
 * Created by fzr on 2018/9/25.
 */
public class CompanyChargeOrderDto {

    @JsonIgnore
    @NotNull
    private Double fee;

    /***
     * 充值金额id
     */
    private Integer rechargeId;
    /**
     * 企业ID
     */
    @NotNull
    private Integer companyId;

    public Double getFee() {
        return fee;
    }

    public void setFee(Double fee) {
        this.fee = fee;
    }

    public Integer getRechargeId() {return rechargeId;}

    public void setRechargeId(Integer rechargeId) {
        this.rechargeId = rechargeId;
    }

    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }
}

