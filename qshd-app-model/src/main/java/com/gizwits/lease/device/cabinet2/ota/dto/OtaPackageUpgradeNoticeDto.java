package com.gizwits.lease.device.cabinet2.ota.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2.ota.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-26 18:56
 * @Description: ${Description}
 */
@Data
public class OtaPackageUpgradeNoticeDto {
    public static final Integer TYPE_CHECK_OTAPACKAGE = 0;//验证固件
    public static final Integer TYPE_UPGRADENOTICE = 1;//通知升级
    private Integer ota_type;
    private Integer otaPackageId;
    private Date otaRuleBeginTime;
}
