package com.gizwits.lease.refund.dto;

import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.NotNull;

/**
 * Copyright (C), 2018-2020, 骑士换电
 *
 * @author :   fuzball
 * @fileName : RefundDepositCityDto
 * @date :     2020/4/2 11:19
 * @description : 线下退款申请城市
 * @history: <author>   <time>       <version>    <desc>
 * 作者姓名     修改时间       版本号         描述
 */
public class RefundDepositCityDto {
    @NotEmpty(message = "省份不能为空")
    @NotNull(message = "省份不能为null")
    private String province;
    @NotEmpty(message = "城市不能为空")
    @NotNull(message = "城市不能为null")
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
