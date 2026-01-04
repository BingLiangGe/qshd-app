package com.gizwits.lease.cabinet2warning.dto;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet.enums
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-30 13:56
 * @Description: 柜子温度异常上报等级
 */
public enum CabinetWarningTemperatureLevel {
        //1:单仓温度大于50度，
        // 2:单仓温度大于53度
        //3:三仓温度大于等于53度
        //4:单仓温度大于等于60度
        //5:单仓温度大于等于68度
        //6:某个仓温度上升过快：1分钟0.5摄氏度
    TEMPERATURELEVEL_NORMAL(0, "恢复正常"),
    TEMPERATURELEVEL_50(1, "单仓温度大于50度"),
    TEMPERATURELEVEL_53(2, "单仓温度大于53度"),
    TEMPERATURELEVEL_MULTIPLE_53(3, "三仓温度大于等于53度"),
    TEMPERATURELEVEL_60(4, "单仓温度大于等于60度"),
    TEMPERATURELEVEL_68(5, "单仓温度大于等于68度"),
    TEMPERATURELEVEL_RAISE_FAST(6, "某个仓温度上升过快：1分钟0.5摄氏度"),


    ;

    Integer type;
    String desc;

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    CabinetWarningTemperatureLevel(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static CabinetWarningTemperatureLevel get(Integer code) {
        for (CabinetWarningTemperatureLevel cabinetWarningTemperatureLevel : values()) {
            if (cabinetWarningTemperatureLevel.type.equals(code)) {
                return cabinetWarningTemperatureLevel;
            }
        }
        return null;
    }
}
