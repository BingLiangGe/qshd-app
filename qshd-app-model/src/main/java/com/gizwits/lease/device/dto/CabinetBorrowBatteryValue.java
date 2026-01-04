package com.gizwits.lease.device.dto;

import lombok.Data;

import java.util.List;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-07-03 14:29
 * @Description: 柜子借出电池电量的阀值
 */
@Data
public class CabinetBorrowBatteryValue {
    private List<String> cabinetMacList;
    CtrlDeviceCabinetOutBatteryParam cabinetOutBatteryParam;

}
