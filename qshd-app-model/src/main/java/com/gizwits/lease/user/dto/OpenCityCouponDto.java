package com.gizwits.lease.user.dto;

import org.hibernate.validator.constraints.NotBlank;

import java.io.Serializable;

/**
 * 开城活动
 * @author : zhousy
 */
public class OpenCityCouponDto implements Serializable {
    /**
     *  有效期
     */
    private String effectiveTime;

    /**
     * 结果
     */
    private Boolean result;

    public String getEffectiveTime() {
        return effectiveTime;
    }

    public void setEffectiveTime(String effectiveTime) {
        this.effectiveTime = effectiveTime;
    }

    public Boolean getResult() {
        return result;
    }

    public void setResult(Boolean result) {
        this.result = result;
    }
}
