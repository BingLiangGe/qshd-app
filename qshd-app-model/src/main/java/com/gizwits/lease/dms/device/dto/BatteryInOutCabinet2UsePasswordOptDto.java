package com.gizwits.lease.dms.device.dto;

import lombok.Data;

import java.util.List;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.dms.device.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-07-11 20:07
 * @Description: 用户通过密码操作柜子的电池记录
 */
@Data
public class BatteryInOutCabinet2UsePasswordOptDto {
    private String cabinetMac;
    List<BatteryInOutCabinetUserPasswordLoginDto> batteryInOutList;
}
