package com.gizwits.lease.cabinet2warning.dto;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-23 16:03
 * @Description: ${Description}
 */
@Data
public class CabinetWarningDto {

    private Integer warning_type;
    private String warning_value;
    private String cabinet_mac;
}
