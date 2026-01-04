package com.gizwits.lease.cabinet2warning.dto;

/**
 *
 * 抽水泵电池电压小于预警值
 *
 * @title: PumpBatteryVolumeStandbyDto
 * @author 胡剑波（Bruce）
 * @date 2020/5/816:54
 */
public class PumpBatteryVolumeStandbyDto {

    //抽水泵电池电压(毫伏)
    private Double pump_battery_volume_standby;


    public Double getPump_battery_volume_standby() {
        return pump_battery_volume_standby;
    }

    public void setPump_battery_volume_standby(Double pump_battery_volume_standby) {
        this.pump_battery_volume_standby = pump_battery_volume_standby;
    }
}
