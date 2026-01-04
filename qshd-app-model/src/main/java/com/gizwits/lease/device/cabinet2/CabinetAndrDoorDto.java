package com.gizwits.lease.device.cabinet2;

import lombok.Data;

import java.util.List;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-27 17:31
 * @Description: 柜子端上报单元仓的版本号
 */
@Data
public class CabinetAndrDoorDto {
    String apk_version;
    Integer fire_dev_ver; //消防版的固件版本
    Integer pump_dev_ver;//水泵版的版本号
    List<CabinetAndrDoorInfo> doors;
    String rule_sno; // 升级规则sno（升级后上报）

}
