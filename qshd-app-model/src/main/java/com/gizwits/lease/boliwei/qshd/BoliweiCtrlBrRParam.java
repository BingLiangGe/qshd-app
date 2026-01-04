package com.gizwits.lease.boliwei.qshd;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.boliwei
 * @Author: Micheal.chen
 * @CreateTime: 2018-11-20 11:36
 * @Description: 新订单流程，业务云下发指令柜子上报ack
 */
@Data
public class BoliweiCtrlBrRParam {
    public static final  Integer RET_SUCCESS=0;
    public static final  Integer RET_FAILURE=1;

    private String type;
    private String sn;
    private Integer ret;

}
