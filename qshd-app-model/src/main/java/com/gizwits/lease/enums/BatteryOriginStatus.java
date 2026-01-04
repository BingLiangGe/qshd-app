package com.gizwits.lease.enums;

/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.enums
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-17 19:19
 * @Description: ${Description}
 */
public enum BatteryOriginStatus {

    GIZWIT(0, "机智云上报"),
    CABINET_REPORT(1, "换电柜"),
    CABINET_ORDER_REPORT(2,"订单"),
    ;


    private Integer code;
    private String desc;

    private BatteryOriginStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static BatteryOriginStatus get(Integer code) {
        for (BatteryOriginStatus batteryStatus : values()) {
            if (batteryStatus.code.equals(code)) {
                return batteryStatus;
            }
        }
        return null;
    }

    public static String batteryStatusDescription(Integer code){
        for (BatteryOriginStatus batteryStatus : values()) {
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
