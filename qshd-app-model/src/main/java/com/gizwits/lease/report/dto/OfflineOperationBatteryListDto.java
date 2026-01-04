package com.gizwits.lease.report.dto;

import lombok.Data;

import java.util.List;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.report.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-06-25 17:19
 * @Description: 线下密码操作柜子出电池和进电池记录
 */
@Data
public class OfflineOperationBatteryListDto {
    /**
     * 柜子mac地址
     */
    private String cabinetMac;

    /**
     * 柜子仓门
     */
    private List<OfflineOperationBatteryInfotDto> batteryInfo;

}
