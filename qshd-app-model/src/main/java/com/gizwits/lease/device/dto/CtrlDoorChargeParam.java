package com.gizwits.lease.device.dto;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-07-01 17:18
 * @Description: 控制仓门停止或启用充电的功能
 */
@Data
public class CtrlDoorChargeParam {

    public static final int enableCharge = 1;
    public static final int disableCharge = 0;

    /**
     * 控制单元仓停止充电或者启用充电
     */
    private String cfg_type = "charge";
    /**
     * 0 = 关闭充电 1 = 开启充电
     */
    private Integer ctrl_type;
    /**
     * 仓门编号
     */
    private Integer idx;


}
