package com.gizwits.lease.user.dto;

import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.Pattern;
import java.io.Serializable;

/**
 * 用户取红包
 *
 */
public class UserGiveMoneyDto implements Serializable {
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
     * couponData券id
     */
    private String couponId;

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

    public String getCouponId() {
        return couponId;
    }

    public void setCouponId(String couponId) {
        this.couponId = couponId;
    }
}
