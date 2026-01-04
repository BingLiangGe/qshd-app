package com.gizwits.lease.device.cabinet2;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2
 * @Author: Micheal.chen
 * @CreateTime: 2019-02-25 19:59
 * @Description: ${Description}
 */
@Data
public class FullCabinetDoorData {

    Integer energy_left;//剩余电量
    Integer doorNo;//仓门
    String sn ;//电池条码
    Integer status;//仓门状态
    Integer banstat;//仓门禁用情况    禁用状态 0 = 启用 1 = 禁用
    Integer battery_chip_realtime_highest_temperature; //电芯实时最高温度


}
