package com.gizwits.lease.enums;

/**
 * 优惠券活动状态
 */
public enum CouponStatusType {

    CONDUCT(0, "进行中"),
    AUDIT(1, "待审核"),
    END(2, "已结束"),
    REFUSE(3, "已拒绝"),
    RELEASE(4,"待发布"),
    LOWER_SHELF(5,"已下架"),
    CANCEL(6,"已取消"),

    ;

    private Integer code;

    private String desc;


    CouponStatusType(Integer code, String desc) {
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
