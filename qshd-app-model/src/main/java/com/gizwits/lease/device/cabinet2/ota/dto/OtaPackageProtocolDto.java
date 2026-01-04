package com.gizwits.lease.device.cabinet2.ota.dto;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2.ota.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-25 13:50
 * @Description: ${Description}
 */
@Data
public class OtaPackageProtocolDto {

    private String url;//请求url
    private String version;
    private  Integer ota_type;//0:柜子apk  1:单元仓固件2.柜子固件
    private String checksum;
    private String access_token;
    private String rule_sno;  // 升级规则的sno

}
