package com.gizwits.lease.boliwei;

import com.gizwits.lease.device.dto.CtrlDeviceCabinetOutBatteryParam;
import com.gizwits.lease.device.dto.CtrlDoorChargeParam;
import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.boliwei
 * @Author: Micheal.chen
 * @CreateTime: 2019-07-03 13:43
 * @Description: 临时测试使用，之后需要删除
 */
@Data
public class TestParam {
    private String mac;
    private CtrlDoorChargeParam ctrlDoorChargeParam;
    private CtrlDeviceCabinetOutBatteryParam ctrlDeviceCabinetOutBatteryParam;
}
