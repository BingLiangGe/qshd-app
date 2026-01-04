package com.gizwits.lease.dms.enums;

public enum WarningParameterEnums {
    //消息处理状态  0 通知（未处理）  1 已接受(处理中)  2 处理完成


    // 以下预警类型  与  CabinetWarningType 中的枚举一一对应  add by 胡剑波
    //start
    SMOKE_ENABLE("smoke_enable", "烟感触发预警"),                   //0 未触发 1 触发
    WAREHOUSE_TEMP("warehouse_temp", "单元仓温度预警"),
    EXTERNAL_POWER_OUTAGE("external_power_outage", "外部断电预警"),
    WATER_TANKS("water_tanks", "消防水箱预警"),                     //0 无水，1 有水
    PUMP_WARNING("pump_warning", "水泵警告预警"),
    BACKUP_BATTERY_VOLTAGE_FIRE_PUMP("backup_battery_voltage_fire_pump", "消防泵备用电池电压预警"),
    FRONT_DOOR("front_door", "前门开关状态预警"),
    CHARGING_STATUS_ABNORMAL("charging_status_abnormal", "充电状态异常预警"),
    CABINET_MAIN_BOARD_BATTERY_STANDBY("cabinet_main_board_battery_standby", "消防工控板备用电池电压预警"),
    PUMP_BATTERY_VOLUME_STANDBY("pump_battery_volume_standby", "抽水泵电池电压预警"),
    BATTERY_CELL_HIGHEST_AND_LOWEST_TEMP("battery_cell_highest_and_lowest_temp", "电芯最高温度and最低温度预警"),
    BATTERY_CELL_HIGHEST_TEMP("battery_cell_highest_temp", "电芯最高温度持续预警"),
    BIGGEST_VOLUME_PRESSURE_DIFF_AND_BIGGEST_VOLUME_VALUE("biggest_volume_pressure_diff_and_biggest_volume_value", "最大电池压差，和最大电池电压范围预警"),
    BIGGEST_VOLUME_PRESSURE_DIFF("biggest_volume_pressure_diff", "最大电池压差预警值"),
    SOC_SUDDEN_CHANGE_RATE("soc_sudden_change_rate", "压降突变预警"),
    SOC_RATE_RISE("soc_rate_rise", "N分钟内SOC增长比例，且连续N次预警"),
    //end



    check_error_BATTERY_CELL_A("check_error_BATTERY_CELL_A", "电芯不良"),
    check_error_BATTERY_LOST("check_error_BATTERY_LOST", "耗电过度"),
    check_error_BATTERY_BALANCE("check_error_BATTERY_BALANCE", "电芯不均衡"),
    check_error_LINE_B("check_error_LINE_B", "记录排线不良"),
    check_error_LINE_A("check_error_LINE_A", "在线排线不良"),
    check_error_BMS("check_error_BMS", "BMS错误"),
    check_error_WATERED("check_error_WATERED", "电池进水"),
    //以下为自定义算法
    check_error_CELL_TEMP("check_error_CELL_TEMP", "电池温度"),
    check_error_CELL_VOLTAGE_DIFF("check_error_CELL_VOLTAGE_DIFF", "压差"),
    check_error_BATTERY_DISCHARGE_ABNORMAL("check_error_BATTERY_DISCHARGE_ABNORMAL", "放电过度"),
    check_error_BMS_Fang("check_error_BMS_Fang", "放电MOS错误"),
    check_error_BMS_Chong("check_error_BMS_Chong", "充电MOS错误"),



    ;

    private String code;
    private String desc;

    public static WarningParameterEnums get(String code) {
        for (WarningParameterEnums msgStatusEnums : values()) {
            if (msgStatusEnums.code.equals(code)) {
                return msgStatusEnums;
            }
        }
        return null;
    }

    WarningParameterEnums(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return this.code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDesc() {
        return this.desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
