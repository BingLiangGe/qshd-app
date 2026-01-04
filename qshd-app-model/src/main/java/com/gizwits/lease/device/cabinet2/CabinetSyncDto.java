package com.gizwits.lease.device.cabinet2;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-10 18:30
 * @Description: 下发给柜子，需要柜子同步业务后台utc 和pin 码
 */
@Data
public class CabinetSyncDto {
    boolean syncUtc;
    boolean syncPin;
    boolean syncCabinetPassword;
    boolean ack_enable;
}
