package com.gizwits.lease.order.dto;

import com.gizwits.lease.order.entity.OrderBase;
import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.order.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-06-14 15:35
 * @Description: 发送指令给机智云的消息
 */
@Data
public class SendCommadDto {

    public static final String  BORROW_ORDER ="借电";
    public static final String  RETURN_ORDER ="还电";
    OrderBase orderBase;
    String cabintMac;
    String OrderType;    //租借 归还
}
