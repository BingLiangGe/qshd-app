package com.gizwits.lease.cabinet2warning.dto;

/**
 * 消防工控板备用电池电压小于预警值
 *
 * @title: CabinetMainBoardBatteryStandbyDto
 * @author 胡剑波（Bruce）
 * @date 2020/5/816:37
 */
public class CabinetMainBoardBatteryStandbyDto {

    //工控板备用电池电压（毫伏，1v = 1000mv）
    private Double cabinet_main_board_battery_standby;


    public Double getCabinet_main_board_battery_standby() {
        return cabinet_main_board_battery_standby;
    }

    public void setCabinet_main_board_battery_standby(Double cabinet_main_board_battery_standby) {
        this.cabinet_main_board_battery_standby = cabinet_main_board_battery_standby;
    }
}
