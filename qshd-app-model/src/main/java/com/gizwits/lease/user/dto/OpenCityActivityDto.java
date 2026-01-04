package com.gizwits.lease.user.dto;

import org.hibernate.validator.constraints.NotBlank;

import java.io.Serializable;

/**
 * 开城活动
 * @author : zhousy
 */
public class OpenCityActivityDto implements Serializable {
    /**
     *  手机号
     */
    @NotBlank
    private String mobile;
    /**
     * 短信验证码
     */
    @NotBlank
    private String message;

    /**
     * 地区类型
     */
    private String cityType;

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCityType() {
        return cityType;
    }

    public void setCityType(String cityType) {
        this.cityType = cityType;
    }
}
