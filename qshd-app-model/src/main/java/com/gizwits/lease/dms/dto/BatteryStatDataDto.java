package com.gizwits.lease.dms.dto;

import lombok.Data;

/**
 * dms首页数据
 */
@Data
public class BatteryStatDataDto {

    /** 电池总数 */
    private Integer batteryTotal;

    /** 活跃电池数 */
    private Integer activeBattery;

    /** 故障电池 */
    private Integer faultBattery;

    /** 累计回收电池数 */
    private Integer recoveryBattery ;

    /** 累计丢失电池 */
    private Integer lostBattery;

    public Integer getBatteryTotal() {
        return batteryTotal;
    }

    public void setBatteryTotal(Integer batteryTotal) {
        this.batteryTotal = batteryTotal;
    }

    public Integer getActiveBattery() {
        return activeBattery;
    }

    public void setActiveBattery(Integer activeBattery) {
        this.activeBattery = activeBattery;
    }

    public Integer getFaultBattery() {
        return faultBattery;
    }

    public void setFaultBattery(Integer faultBattery) {
        this.faultBattery = faultBattery;
    }

    public Integer getRecoveryBattery() {
        return recoveryBattery;
    }

    public void setRecoveryBattery(Integer recoveryBattery) {
        this.recoveryBattery = recoveryBattery;
    }

    public Integer getLostBattery() {
        return lostBattery;
    }

    public void setLostBattery(Integer lostBattery) {
        this.lostBattery = lostBattery;
    }
}
