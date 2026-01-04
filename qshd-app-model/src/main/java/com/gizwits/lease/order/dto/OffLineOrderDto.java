package com.gizwits.lease.order.dto;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.order.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-04-12 10:48
 * @Description: ${Description}
 */
@Data
public class OffLineOrderDto {
    /**
     * 电池条码
     */
    private String barCode;
    /**
     * 柜门
     */
    private Integer doorNO;
    /**
     * 订单状态 OrderAbnormalReason.java 枚举类
     *
     */
    private Integer orderResultStatus;

    private String orderNo;

    private Integer orderInOrOutType;  //0 代表借订单 1代表归还订单  OrderInOrOutType.java

    private String dms_password;

    private long order_time;
}
