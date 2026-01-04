package com.gizwits.lease.device.dto;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-07-02 15:10
 * @Description: 控制柜子借出电池电量的阀值的配置
 */
@Data
public class CtrlDeviceCabinetOutBatteryParam {

    private String cfg_type; //BoliweiCtrlDoorStateRParamCfgType.SET_CABINET_BR_ELE.getType ()
    private Integer value;  //默认是90


}
