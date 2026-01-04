package com.gizwits.lease.dms.device.protocol;

import io.swagger.models.auth.In;
import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.boliwei.qshd
 * @Author: Micheal.chen
 * @CreateTime: 2018-11-24 12:05
 * @Description: ${Description}
 */
@Data
public class CtrlParam {
    public static final Integer ADD_BAT = 1;    //添加电池
    public static final Integer GET_BAT = 2;    //取出电池

    private Integer ctrl_type;
    private Integer Index; //仓门
    private String sn;


    public CtrlParam(Integer ctrl_type) {
        this.ctrl_type = ctrl_type;
    }




}
