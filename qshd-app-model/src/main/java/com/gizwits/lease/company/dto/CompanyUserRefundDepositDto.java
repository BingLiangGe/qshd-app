package com.gizwits.lease.company.dto;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 退还企业用户押金
 * Created by fuzball on 2018/9/20.
 */
public class CompanyUserRefundDepositDto implements Serializable {
    /**
     * 企业ID
     */

    private Integer companyId;

    /**
     * 订单号
     */
    @NotNull
    private String chargeOrderNo;


    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }

    public String getChargeOrderNo() {
        return chargeOrderNo;
    }

    public void setChargeOrderNo(String chargeOrderNo) {
        this.chargeOrderNo = chargeOrderNo;
    }
}
