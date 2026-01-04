package com.gizwits.lease.dms.device.dto;

import lombok.Data;

/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.model.device.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-19 18:11
 * @Description: ${Description}
 */
@Data
public class CabinetDeviceQueryDto {
//    private String country;
    private String province;
    private String city;
    private Integer userId;
}
