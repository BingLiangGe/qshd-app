package com.gizwits.lease.boliwei.qshd;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.boliwei.qshd
 * @Author: Micheal.chen
 * @CreateTime: 2018-11-29 19:03
 * @Description: ${Description}
 */
@Data
public class QshdBatteryParam {

    private String battery_alarm;
    private String battery_soh;
    private String status_time;
    private String battery_soc;
    private String sn;
    private String bat_temp;
    private String Cycle_Counter;
    private String PackVoltage;
    private String battery_error;




}
