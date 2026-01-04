package com.gizwits.lease.cabinet.enums;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet.enums
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-23 15:13
 * @Description: ${Description}
 */
public enum  CabinetWarningType {
//    1烟感 2温度异常 3外部断电 4水箱有无水5水泵警告6消防泵备用电池电压警告7前门开关状态8充电状态异常9工控板备用电池电压警告

    SMOKE_ENABLE(1, "烟感警告"),
    WAREHOUSE_TEMP(2, "单元仓温度警告"),
    EXTERNAL_POWER_OUTAGE(3, "外部断电警告"),
    WATER_TANKS(4, "水箱警告"),
    PUMP_WARNING(5, "水泵警告"),
    BACKUP_BATTERY_VOLTAGE_FIRE_PUMP(6, "消防泵备用电池电压警告"),
    FRONT_DOOR(7, "前门开关状态警告"),
    CHARGING_STATUS_ABNORMAL(8, "充电状态异常警告"),
    CABINET_MAIN_BOARD_BATTERY_STANDBY(9, "消防工控板备用电池电压小于预警值"),
    PUMP_BATTERY_VOLUME_STANDBY(10, "抽水泵电池电压小于预警值"),                                                        //高风险
    BATTERY_CELL_HIGHEST_AND_LOWEST_TEMP(11, "电芯最高温度、最低温度都大于预警值"),                                      //事故级别
    BATTERY_CELL_HIGHEST_TEMP(12, "电芯最高温度持续五分钟都大于预警值"),                                                 //事故级别
    BIGGEST_VOLUME_PRESSURE_DIFF_AND_BIGGEST_VOLUME_VALUE(13, "最大电池压差大于预警值，并且最大电池电压大于4.25v小于4.3v"),//高风险
    BIGGEST_VOLUME_PRESSURE_DIFF(14, "最大电池压差大于预警值"),                                                       //高风险
    SOC_SUDDEN_CHANGE_RATE(15, "压降突变，大于预警百分比"),                                                                  //高风险
    SOC_RATE_RISE(16, "5分钟内SOC增长小于预警值，且连续3次")                                                           //高风险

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

    CabinetWarningType(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static CabinetWarningType get(Integer code) {
        for (CabinetWarningType cabinetWarningType : values()) {
            if (cabinetWarningType.type.equals(code)) {
                return cabinetWarningType;
            }
        }
        return null;
    }
}
