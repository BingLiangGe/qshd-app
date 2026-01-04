package com.gizwits.lease.device.dto;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-07-08 14:15
 * @Description: 柜子重启记录
 */
@Data
public class RebootResult {

    String cabinetMac;
    String rebootResultDesc;

}
