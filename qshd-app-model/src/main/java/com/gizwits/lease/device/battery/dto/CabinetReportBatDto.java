package com.gizwits.lease.device.battery.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.model.device.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-18 11:01
 * @Description: ${Description}
 */
@Data
public class CabinetReportBatDto implements Serializable {
    private String cabinetMac;
    private List<BatteryUpdateDto> batteryUpdateDtoList;


}
