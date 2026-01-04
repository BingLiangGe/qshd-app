package com.gizwits.lease.wallet.dto;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * Description:退款押金单申请
 * User: yinhui
 * Date: 2018-04-24
 */
public class RefundDepositeOrderDto implements Serializable{

    /**
     * 验证码
     */
    @NotNull
    private String messageCode;
    /**
     * 用户id
     */
    @NotNull
    private Integer userId;
    /**
     * 手机号
     */
    @NotNull
    private String mobile;
    /**
     * 省
     */
    private String province;
    /**
     * 市
     */
    private String city;
    /**
     * 退款原因id
     */
    private String reason_id;
    /**
     * 退款原因内容
     */
    private String reason_context;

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

    public String getMessageCode() {
        return messageCode;
    }

    public void setMessageCode(String messageCode) {
        this.messageCode = messageCode;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getReason_context() {
        return reason_context;
    }

    public void setReason_context(String reason_context) {
        this.reason_context = reason_context;
    }

    public String getReason_id() {
        return reason_id;
    }

    public void setReason_id(String reason_id) {
        this.reason_id = reason_id;
    }
}
