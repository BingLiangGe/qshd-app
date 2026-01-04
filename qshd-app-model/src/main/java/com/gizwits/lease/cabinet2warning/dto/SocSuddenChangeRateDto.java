package com.gizwits.lease.cabinet2warning.dto;

/**
 *
 * 压降突变，大于预警百分比
 *
 * @title: SocSuddenChangeRateDto
 * @author 胡剑波（Bruce）
 * @date 2020/5/817:27
 */
public class SocSuddenChangeRateDto {

    /** 级别：0 = 事故级别，1 = 高风险 */
    private Integer security_level;

    /** 电池条码 */
    private String battery_sno;

    /** 仓门ID */
    private String door_id;

    //压降突变值（百分比）
    private Double soc_sudden_change_rate;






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

    public Double getSoc_sudden_change_rate() {
        return soc_sudden_change_rate;
    }

    public void setSoc_sudden_change_rate(Double soc_sudden_change_rate) {
        this.soc_sudden_change_rate = soc_sudden_change_rate;
    }
}
