package com.gizwits.lease.coupon.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * 邀请详情返回
 */
public class InviterDetail {

    /** 被邀请人用户id */
    private Integer inviteeId;

    /** 邀请人昵称 */
    private String name;

    /** 失效、邀请、返券、缴费 时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date utime;

    /** 手机号（站长纳新） */
    private String mobile;

    /** 失效原因 */
    private String failurecause;

    /** 返利次数 */
    private String rebateNumber;

    public Integer getInviteeId() {
        return inviteeId;
    }

    public void setInviteeId(Integer inviteeId) {
        this.inviteeId = inviteeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Date getUtime() {
        return utime;
    }

    public void setUtime(Date utime) {
        this.utime = utime;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getFailurecause() {
        return failurecause;
    }

    public void setFailurecause(String failurecause) {
        this.failurecause = failurecause;
    }

    public String getRebateNumber() {
        return rebateNumber;
    }

    public void setRebateNumber(String rebateNumber) {
        this.rebateNumber = rebateNumber;
    }
}
