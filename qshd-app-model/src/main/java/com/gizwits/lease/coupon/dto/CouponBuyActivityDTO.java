package com.gizwits.lease.coupon.dto;

import java.io.Serializable;

/**
 * 优惠券购买活动
 *
 * @author 胡剑波（Bruce）
 * @title
 * @date 2020/05/28 17:26
 */
public class CouponBuyActivityDTO implements Serializable {
    private static final long serialVersionUID = 9161598085711271235L;

    /**
     * 活动类型匹配ID
     */
    private Integer activeId;

    /**
     * 签名秘钥
     */
    private String verifySign;

    /**
     *  手机号
     */
    private String mobile;

    /**
     * 短信验证码
     */
    private String verifyCode;


    public Integer getActiveId() {
        return activeId;
    }

    public void setActiveId(Integer activeId) {
        this.activeId = activeId;
    }

    public String getVerifySign() {
        return verifySign;
    }

    public void setVerifySign(String verifySign) {
        this.verifySign = verifySign;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getVerifyCode() {
        return verifyCode;
    }

    public void setVerifyCode(String verifyCode) {
        this.verifyCode = verifyCode;
    }
}
