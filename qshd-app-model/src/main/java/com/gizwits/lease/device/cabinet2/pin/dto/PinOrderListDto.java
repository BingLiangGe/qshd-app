package com.gizwits.lease.device.cabinet2.pin.dto;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2.pin.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-04-22 16:57
 * @Description: ${Description}
 */
@Data
public class PinOrderListDto {

    private long order_end_time;
    private Integer orderInOrOutType;  //0 代表借订单 1代表归还订单  OrderInOrOutType.java
    private Integer pinkey;
    private String orderNo;//操作编号，订单号加三位随机数
    private Integer doorNo;
    private String barCode;
    private Integer orderResultType;   //OrderAbnormalReason.java
    private Object errs;  //无电池出来的时候上报--- 有电池出来的时候上报：List<BoliweiCtrlResponseParamErrs>

}
