package com.gizwits.lease.device.cabinet2.ota.dto;

import lombok.Builder;
import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2.ota.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-20 14:33
 * @Description: ${Description}
 */
@Data
@Builder
public class OtaPackageDownLoadDto {
    private Integer ota_type;//0：柜子apk  1单元仓固件2.消防系统固件 3.柜子的固件
    private String ota_version;
    private String cabinet_mac;
}
