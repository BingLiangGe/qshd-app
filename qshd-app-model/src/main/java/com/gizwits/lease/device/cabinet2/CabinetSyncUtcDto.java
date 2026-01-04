package com.gizwits.lease.device.cabinet2;

import lombok.Data;

import java.util.List;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-06 18:56
 * @Description: 柜子同步业务后台服务器的utc
 */
@Data
public class CabinetSyncUtcDto {

    private List<String> cabinetSnoList;
}
