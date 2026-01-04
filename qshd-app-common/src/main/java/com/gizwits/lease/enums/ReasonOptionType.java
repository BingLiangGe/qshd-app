package com.gizwits.lease.enums;

/**
 * 下拉框枚举
 */
public enum ReasonOptionType {
    ENABLE(1, "启用仓门下拉框"),
    PROHIBIT(0, "禁用仓门下拉框"),
    NORMAL(2, "设置正常下拉框"),
    STATION_REGISTER_CITY(3, "站长小程序注册地区下拉框"),
    STATION_BANK_CARD(4, "站长小程序银行卡下拉框"),
    ;
    private Integer code;
    private String message;

    ReasonOptionType(Integer code, String message) {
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
