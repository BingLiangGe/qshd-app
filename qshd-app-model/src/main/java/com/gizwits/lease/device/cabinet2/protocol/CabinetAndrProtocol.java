package com.gizwits.lease.device.cabinet2.protocol;

import lombok.Data;

/**
 * @BelongsProject: qshd-netty
 * @BelongsPackage: com.qshd.netty.protocol
 * @Author: Micheal.chen
 * @CreateTime: 2019-02-20 14:49
 * @Description: ${Description}
 */
@Data
public class CabinetAndrProtocol {

    private Integer type;//控制类型
    private Object data;//内容
    private long ts;// 时间戳
    private String mac;
    private Integer from ;//0柜子，1服务端，2小程序端
    private boolean ack;


}
