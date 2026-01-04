package com.gizwits.lease.cabinet2warning.dto;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet2warning.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-30 16:41
 * @Description: 温度预警
 */
public class TemperatureWarningValueDto {
    private Integer door_no;
    private Integer level;
    private Double value;


    public Integer getDoor_no() {
        return door_no;
    }

    public void setDoor_no(Integer door_no) {
        this.door_no = door_no;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public Double getValue() {
        return value;
    }

    public void setValue(Double value) {
        this.value = value;
    }
}
