package com.gizwits.lease.device.battery.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * 电池疑似丢失query查询条件
 */
@Data
public class BatteryDoubltLossQueryDto {
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String endTime;
    //企业id
    private String companyId;
    //企业名称
    private String companyName;
    //电池条码
    private String orderBaSn;
    //设备站点名称
    private String deviceMacName;
    //设备站点名称 sno方式
    private String deviceSnoName;
    //设备Mac地址
    private String deviceMac;
    //用户ID
    private Integer userId;
    //订单号
    private String orderNo;

}
