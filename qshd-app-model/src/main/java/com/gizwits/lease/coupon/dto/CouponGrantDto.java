package com.gizwits.lease.coupon.dto;

import lombok.Data;

import java.util.List;


/**
 * 优惠券发放Dto
 */
public class CouponGrantDto {

    public static final Integer AGREE = 1;   // 同意
    public static final Integer REFUSE = 2;  // 拒绝

    public static final Integer PEOPLE = 0;   // 个人
    public static final Integer COMPANY = 1;  // 企业

    private Integer couponId;
    /**
     * 用户/企业id 集合 客服发卷用
     */
    private List<Integer> ids;
    /**
     * 原因
     */
    private String remarks;

    /**
     * 动作  1 同意 2 拒绝审核
     */
    private Integer action;

    /** 发放优惠券类型 0 个人  1 企业 */
    private Integer grantType;

    public Integer getCouponId() {
        return couponId;
    }

    public void setCouponId(Integer couponId) {
        this.couponId = couponId;
    }

    public List<Integer> getIds() {
        return ids;
    }

    public void setIds(List<Integer> ids) {
        this.ids = ids;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Integer getAction() {
        return action;
    }

    public void setAction(Integer action) {
        this.action = action;
    }

    public Integer getGrantType() {
        return grantType;
    }

    public void setGrantType(Integer grantType) {
        this.grantType = grantType;
    }

}