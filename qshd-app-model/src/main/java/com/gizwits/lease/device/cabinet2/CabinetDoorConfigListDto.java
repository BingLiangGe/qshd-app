package com.gizwits.lease.device.cabinet2;

import lombok.Data;

import java.util.List;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-07 11:36
 * @Description:  柜子上报的禁用的仓门情况，柜子同步业务后台的仓门禁用情况
 */
@Data
public class CabinetDoorConfigListDto {

    List<CabinetDoorConfig> doorConfigs;
}
