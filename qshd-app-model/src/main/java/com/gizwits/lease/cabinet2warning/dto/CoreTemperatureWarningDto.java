package com.gizwits.lease.cabinet2warning.dto;

/**
 *  电芯最高温度、最低温度 预警值
 *
 * @title: CoreTemperatureWarningDto
 * @author 胡剑波（Bruce）
 * @date 2020/5/7 9:32
 */
public class CoreTemperatureWarningDto {


    /** 级别：0 = 事故级别，1 = 高风险 */
    private Integer security_level;

    /** 电池条码 */
    private String battery_sno;

    /** 仓门ID */
    private String door_id;

    /** T1 电芯最高温 */
    private Double battery_cell_highest_temp;

    /** T2 电芯最低温 */
    private Double battery_cell_lowest_temp;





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

    public Double getBattery_cell_lowest_temp() {
        return battery_cell_lowest_temp;
    }

    public void setBattery_cell_lowest_temp(Double battery_cell_lowest_temp) {
        this.battery_cell_lowest_temp = battery_cell_lowest_temp;
    }
}
