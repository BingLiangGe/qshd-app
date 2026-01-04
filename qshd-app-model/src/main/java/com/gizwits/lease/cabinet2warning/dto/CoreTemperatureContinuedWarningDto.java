package com.gizwits.lease.cabinet2warning.dto;

/**
 *  电芯温度持续N分钟超过预警值
 *
 * @title: CoreTemperatureWarningDto
 * @author 胡剑波（Bruce）
 * @date 2020/5/7 9:32
 */
public class CoreTemperatureContinuedWarningDto {


    /** 级别：0 = 事故级别，1 = 高风险 */
    private Integer security_level;


    /** 电池条码 */
    private String battery_sno;

    /** 仓门ID */
    private String door_id;


    /** 电芯最高温 */
    private Double battery_cell_highest_temp;


    /** 最高温持续N分钟（每分钟检测一次） */
    private Double constant_high_temp_larger_than_65_time;





    public Integer getSecurity_level() {
        return security_level;
    }

    public void setSecurity_level(Integer security_level) {
        this.security_level = security_level;
    }

    public String getBattery_sno() {
        return battery_sno;
    }

    public void setBattery_sno(String battery_sno) {
        this.battery_sno = battery_sno;
    }

    public String getDoor_id() {
        return door_id;
    }

    public void setDoor_id(String door_id) {
        this.door_id = door_id;
    }

    public Double getBattery_cell_highest_temp() {
        return battery_cell_highest_temp;
    }

    public void setBattery_cell_highest_temp(Double battery_cell_highest_temp) {
        this.battery_cell_highest_temp = battery_cell_highest_temp;
    }

    public Double getConstant_high_temp_larger_than_65_time() {
        return constant_high_temp_larger_than_65_time;
    }

    public void setConstant_high_temp_larger_than_65_time(Double constant_high_temp_larger_than_65_time) {
        this.constant_high_temp_larger_than_65_time = constant_high_temp_larger_than_65_time;
    }
}
