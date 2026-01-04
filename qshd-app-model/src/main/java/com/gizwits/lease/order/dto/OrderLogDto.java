package com.gizwits.lease.order.dto;

import lombok.Data;

import javax.print.attribute.IntegerSyntax;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.order.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-07-05 11:21
 * @Description: 记录订单操作过程中的日志行为
 */
@Data
public class OrderLogDto {

    private String orderNo;
    private String barCode;
    private Integer resultType;
    private String cabinetMac;
    private Integer doorNo;
    private String logType;  // CommandLogType.java
    /** 消息来源 0柜子，1服务端，2小程序端， 3"运营管理后台"， 4"运营助手"   详见 CabinetAndrProtocolFrom */
    private Integer from;

    /** 柜子类型 1 一代柜 2 2代柜 */
    private Integer cabinetType;

    /** 订单用户操作的id */
    private Integer userId;


}
