package com.gizwits.lease.dms.enums;

public enum BatterySourceEnums {

    MOBILE_SCAN_CODE( 0,"小程序端扫码"),
    WEB_TERMINAL_ENTRY( 1,"分仓录入"),
    CABINET_REPORT(2,"柜子上报"),
    BATTERY_CARD_REPORTING(3,"电池打卡上报"),
    FACTORY_ENTRY(4,"总仓录入"),
    ORDER(5,"订单使用上报"),
    BACKEND(6,"运营后台结束订单,丢失上报")
    ;

    private Integer code;
    private String desc;

    private BatterySourceEnums(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return this.code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getDesc() {
        return this.desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
