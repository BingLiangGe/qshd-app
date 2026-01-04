package com.gizwits.lease.enums;

public enum PointEnum {
    UNPAID(0,"未缴费"),
    PAYMENTUNDETERMINED(1,"已缴费未确定"),
    PAYMENTSHAVEBEENDETERMINED(2,"已缴费已确定"),
    REBATE(3,"已返点"),;
    private Integer code;
    private String desc;

    PointEnum(Integer code, String desc) {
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
