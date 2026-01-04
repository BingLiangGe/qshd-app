package com.gizwits.lease.device.entity.dto;

import lombok.Data;

import java.util.List;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.entity.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-04-08 13:32
 * @Description: ${Description}
 */
@Data
public class DeviceSimInfoQueryDto {
    private List<String> cabinetMac;
}
