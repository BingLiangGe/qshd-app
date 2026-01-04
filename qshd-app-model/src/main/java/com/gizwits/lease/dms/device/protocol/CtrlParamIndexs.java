package com.gizwits.lease.dms.device.protocol;

import lombok.Data;

@Data
public class CtrlParamIndexs {
    public static final Integer ADD_BAT = 1;    //开指定仓
    public static final Integer GET_BAT = 2;    //开所有仓

    private Integer ctrl_type;
    private Integer[] Index; //仓门
    private String sn;


    public CtrlParamIndexs(Integer ctrl_type) {
        this.ctrl_type = ctrl_type;
    }
}
