package com.gizwits.lease.leasecar.dto;

import org.hibernate.validator.constraints.NotBlank;

/**
 * @author 胡剑波（Bruce）
 * @title
 * @date 2020/08/07 14:39
 */
public class GetLeaseCarSetMealDTO {

    /**
     * 省
     */
    @NotBlank(message = "省不能为空")
    private String province;

    /**
     * 市
     */
    @NotBlank(message = "市不能为空")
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
}
