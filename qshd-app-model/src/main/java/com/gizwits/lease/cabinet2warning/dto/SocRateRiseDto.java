package com.gizwits.lease.cabinet2warning.dto;

/**
 *
 * 5分钟内SOC增长小于预警值，且连续3次
 *
 * @title: SocRateRiseDto
 * @author 胡剑波（Bruce）
 * @date 2020/5/817:31
 */
public class SocRateRiseDto {

    /** 级别：0 = 事故级别，1 = 高风险 */
    private Integer security_level;

    /** 电池条码 */
    private String battery_sno;

    /** 仓门ID */
    private String door_id;

    //SOC5分钟内增长斜率（百分比）
    private Double soc_rate_rise;

    //连续监测次数
    private Double constant_times;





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

    public Double getSoc_rate_rise() {
        return soc_rate_rise;
    }

    public void setSoc_rate_rise(Double soc_rate_rise) {
        this.soc_rate_rise = soc_rate_rise;
    }

    public Double getConstant_times() {
        return constant_times;
    }

    public void setConstant_times(Double constant_times) {
        this.constant_times = constant_times;
    }
}
