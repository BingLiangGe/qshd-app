package com.gizwits.lease.company.dto;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 企业代缴用户押金
 * Created by fuzball on 2018/9/20.
 */
public class CompanyUserPayDepositDto implements Serializable {
    /**
     * 企业ID
     */

    private Integer companyId;

    /**
     * 企业员工ID
     */
    @NotNull
    private Integer companyUserId;

    /**
     * 省份
     */
    private String province;
    /**
     * 城市
     */
    private String city;

    /**
     * 1 余额代缴  2 不可退余额代缴
     */
    private Integer type;

    /**
     * 备注
     */
    private String remark;

    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }

    public Integer getCompanyUserId() {
        return companyUserId;
    }

    public void setCompanyUserId(Integer companyUserId) {
        this.companyUserId = companyUserId;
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

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
