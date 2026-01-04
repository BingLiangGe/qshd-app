package com.gizwits.lease.coupon.dto;

import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @Author fuzball
 * @Description 活动领取优惠券
 * @Date 2020/5/20 15:54
 * @Param
 * @return
 **/
public class ReceiveCouponActiveDto implements Serializable {
    /**
     *  手机号
     */
    @NotBlank(message = "手机号不能为空")
    private String mobile;
    /**
     * 短信验证码
     */
    @NotBlank(message = "请输入验证码")
    private String message;

    /**
     * 活动类型匹配ID
     */
    private Integer activeId;
    /**
     * 签名秘钥
     */
    @NotBlank(message = "签名不能为空")
    private String verifySign;
    /**
     * 购买活动ID
     */
    private Integer buyActiveId;
    /**
     * 活动城市
     */
    private String city;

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

    public Integer getActiveId() {
        return activeId;
    }

    public void setActiveId(Integer activeId) {
        this.activeId = activeId;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getVerifySign() {
        return verifySign;
    }

    public void setVerifySign(String verifySign) {
        this.verifySign = verifySign;
    }

    public Integer getBuyActiveId() {
        return buyActiveId;
    }

    public void setBuyActiveId(Integer buyActiveId) {
        this.buyActiveId = buyActiveId;
    }

    @Override
    public String toString() {
        return "ReceiveCouponActiveDto{" +
                "mobile='" + mobile + '\'' +
                ", message='" + message + '\'' +
                ", activeId=" + activeId +
                ", verifySign='" + verifySign + '\'' +
                ", buyActiveId=" + buyActiveId +
                ", city='" + city + '\'' +
                '}';
    }
}
