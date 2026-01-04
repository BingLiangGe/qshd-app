package com.gizwits.lease.enums;

/**
 *  优惠券发放条件
 */
public enum CouponGrantConditionType {


    OLD_BELT_NEW(1, "老带新"),
    CUSTOM_SERVICE_REWARD(2, "客服奖励"),
    USER_RECEIPT(3, "用户领取"),   //创建用户领取的优惠券，不用设置优惠券数量


    ;

    private Integer code;

    private String desc;


    CouponGrantConditionType(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
