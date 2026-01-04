package com.gizwits.lease.device.cabinet2.ota.dto;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2.ota.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-26 18:51
 * @Description: ${Description}
 */
@Data
public class OtaPackageVerifyDto {

    /**
     * 柜子的mac
     */
    private String cabinetMac;

    /**
     * 升级包id
     */
    private Integer otaPackageId;

}
