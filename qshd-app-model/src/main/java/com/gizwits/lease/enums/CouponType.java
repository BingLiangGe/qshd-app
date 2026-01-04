package com.gizwits.lease.enums;

public enum CouponType {

    RETURN_POINT(0, "返点优惠券"),
    IMMEDIATE(1, "即时优惠券"),  //天数券
    ACTIVITY(2, "满减卷"),  //现金券

    ;

    private Integer code;

    private String desc;


    CouponType(Integer code, String desc) {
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
