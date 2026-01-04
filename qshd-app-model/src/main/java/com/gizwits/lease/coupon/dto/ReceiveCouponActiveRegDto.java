package com.gizwits.lease.coupon.dto;

import org.hibernate.validator.constraints.NotBlank;

import java.io.Serializable;
import java.util.List;

/**
 * @Author fuzball
 * @Description 活动领取优惠券 注册/登录
 * @Date 2020/5/20 15:54
 * @Param
 * @return
 **/
public class ReceiveCouponActiveRegDto implements Serializable {
    /**
     *  手机号
     */
    @NotBlank(message = "手机号不能为空")
    private String mobile;

    /**
     * 签名秘钥
     */
    @NotBlank(message = "签名不能为空")
    private String verifySign;
    /**
     * 活动类型匹配ID
     */
    private Integer activeId;
    /**
     * 购买活动ID
     */
    private Integer buyActiveId;

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getVerifySign() {
        return verifySign;
    }

    public void setVerifySign(String verifySign) {
        this.verifySign = verifySign;
    }

    public Integer getActiveId() {
        return activeId;
    }

    public void setActiveId(Integer activeId) {
        this.activeId = activeId;
    }

    public Integer getBuyActiveId() {
        return buyActiveId;
    }

    public void setBuyActiveId(Integer buyActiveId) {
        this.buyActiveId = buyActiveId;
    }

    @Override
    public String toString() {
        return "ReceiveCouponActiveRegDto{" +
                "mobile='" + mobile + '\'' +
                ", verifySign='" + verifySign + '\'' +
                ", activeId=" + activeId +
                ", buyActiveId=" + buyActiveId +
                '}';
    }
}
