package com.gizwits.lease.dms.enums;

public enum BatteryStatus {
    IN_WAREHOUSE(0, "入库"),
    OUT_WAREHOUSE(1, "出库"),
    SERVICE_CABINET(2,"服务中-换电柜中"),
    SERVICE_ORDER(3,"服务中-订单中"),
    SERVICE_ORDER_END(4,"服务中-订单中-运营结束"),
    REPAIR(5,"报修"),
    OPERATOR(6,"待补电池"),
    RETURNED_FACTORY(7,"已返厂"),
    LOSS(8,"丢失"),
    UNKNOW(9,"未知"),
    SUSPICIOUS(10,"可疑"),
    RETURN_GOODS(11,"退货"),
    INVALID(12,"无效"),
    RECOVERY(13,"回收"),
    OCCUPY(14,"占用"),
    RETURN_FACTORY(15,"待入库电池"),

    ;


    private Integer code;
    private String desc;

    private BatteryStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static BatteryStatus get(Integer code) {
        for (BatteryStatus batteryStatus : values()) {
            if (batteryStatus.code.equals(code)) {
                return batteryStatus;
            }
        }
        return null;
    }

    public static String batteryStatusDescription(Integer code){
        for (BatteryStatus batteryStatus : values()) {
            if (batteryStatus.code.equals(code)) {
                return batteryStatus.getDesc();
            }
        }
        return  "未知的异常状态";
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
