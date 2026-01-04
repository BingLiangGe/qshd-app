package com.gizwits.lease.enums;

/**
 * 返卷类型
 */
public enum ReturnCouponType {

    REWIND(1,"已返卷"),
    NO_REWIND(2, "未返卷"),
    INVALID(3, "已失效"),   // 绑定用户三天内未购买月卡，视为已失效
    WAIT_COUPON(4, "已确认，待返券"),   // 定制活动规则是 邀请满6个人才返券，故加一种状态
    ;
    private Integer code;
    private String message;

    ReturnCouponType(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
