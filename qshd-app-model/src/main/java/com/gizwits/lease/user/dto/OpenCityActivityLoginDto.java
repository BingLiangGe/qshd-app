package com.gizwits.lease.user.dto;

import org.hibernate.validator.constraints.NotBlank;

import java.io.Serializable;

/**
 * 开城活动
 * @author : zhousy
 */
public class OpenCityActivityLoginDto implements Serializable {
    /**
     *  手机号
     */
    @NotBlank
    private String mobile;

    /** 地区类型 */
    @NotBlank
    private String cityType;

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getCityType() {
        return cityType;
    }

    public void setCityType(String cityType) {
        this.cityType = cityType;
    }
}
