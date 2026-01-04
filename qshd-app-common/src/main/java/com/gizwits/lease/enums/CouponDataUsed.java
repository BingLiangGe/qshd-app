package com.gizwits.lease.enums;

public enum CouponDataUsed {
    // 用户优惠券状态 1:正常 2:已使用 7:已失效
    DEFAUILT(0,"未知状态"),
    NORMAL(1, "正常"),
    CONSUMED(2, "已使用"),
    INVALID(7, "已失效"),
    ;
    private Integer used;
    private String message;

    CouponDataUsed(Integer used, String message) {
        this.used = used;
        this.message = message;
    }

    public Integer getUsed() {
        return used;
    }

    public String getMessage() {
        return message;
    }
}
