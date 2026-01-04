package com.gizwits.lease.device.battery.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.model.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-15 18:08
 * @Description: ${Description}
 */
@Data
public class BatteryUpdateDto implements Serializable {

    //电池条码
    private String barCode;
    //单元仓编号
    private Integer cabinetIndex;
    //订单号
    private String orderNo;
    //电池状态
    private Integer batteryStatus;
    //备注
    private String remark;
    //来源
    private Integer source;


}
