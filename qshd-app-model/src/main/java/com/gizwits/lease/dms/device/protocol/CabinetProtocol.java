package com.gizwits.lease.dms.device.protocol;

import lombok.Data;

@Data
public class CabinetProtocol {
    //开仓
    public static final String OPEN_DOOR_R ="open_door_r";

    //操作码
    private String op;
    //协议版本号。1.00
    private String ver = "1.3";
    //操作序号，防止重复操作
    private String ctrl_number;
    //参数。该字段内包含与操作相关的参数，不同项目可能包含的参数也不同。
    private CtrlParam param;
    //Unix时间戳。字符串格式，1510030614
    private long ts;

    public CabinetProtocol(){

    }

    public CabinetProtocol(String op){
    this.op=op;
    }

}
