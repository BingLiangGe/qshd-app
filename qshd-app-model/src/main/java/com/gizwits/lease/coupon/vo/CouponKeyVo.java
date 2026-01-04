package com.gizwits.lease.coupon.vo;

import io.swagger.annotations.ApiModelProperty;
import org.hibernate.validator.constraints.NotEmpty;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.constraints.NotNull;

/**
 * <p>
 * 优惠券-兑换码
 * </p>
 *
 * @author fuzball
 * @since 2018-08-09
 */

public class CouponKeyVo {

    /**
     * 优惠券SN兑换码
     */
    @ApiModelProperty
    @Autowired
    @NotEmpty(message = "请填写完整的兑换码")
    private String couponKey;
//    @NotEmpty(message = "openID未传递")
    private String wxOpenId;

    public String getCouponKey() {
        return couponKey;
    }

    public void setCouponKey(String couponKey) {
        this.couponKey = couponKey;
    }

    public String getWxOpenId() {
        return wxOpenId;
    }

    public void setWxOpenId(String wxOpenId) {
        this.wxOpenId = wxOpenId;
    }
}
