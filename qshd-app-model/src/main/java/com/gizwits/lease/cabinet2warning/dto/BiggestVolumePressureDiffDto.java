package com.gizwits.lease.cabinet2warning.dto;

/**
 *
 * 最大电池压差大于预警值，并且最大电池电压大于4.25v小于4.3v
 *
 * @title: BiggestVolumePressureDiffDto
 * @author 胡剑波（Bruce）
 * @date 2020/5/817:10
 */
public class BiggestVolumePressureDiffDto {


    /** 级别：0 = 事故级别，1 = 高风险 */
    private Integer security_level;

    /** 电池条码 */
    private String battery_sno;

    /** 仓门ID */
    private String door_id;


    //最大电池压差(毫伏)
    private Double biggest_volume_pressure_diff;

    //最大电池电压(毫伏)
    private Double biggest_volume_value;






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

    public Double getBiggest_volume_pressure_diff() {
        return biggest_volume_pressure_diff;
    }

    public void setBiggest_volume_pressure_diff(Double biggest_volume_pressure_diff) {
        this.biggest_volume_pressure_diff = biggest_volume_pressure_diff;
    }

    public Double getBiggest_volume_value() {
        return biggest_volume_value;
    }

    public void setBiggest_volume_value(Double biggest_volume_value) {
        this.biggest_volume_value = biggest_volume_value;
    }
}
