package com.gizwits.lease.device.vo;

import java.math.BigDecimal;
import java.util.Date;

import lombok.Data;

@Data
public class DeviceBatteryReportVo {
    private String sno; //设备序列号
    private Date ctime; //添加时间
    private Date utime; //更新时间
    private Date locationUtime; //位置更新时间
    private String name; //设备名称
    private String mac; //MAC地址
    private String barCode; //电池条码
    private String workStatus; //设备工作状态,0:离线,1:空闲 2:使用中 3:故障中 4:禁用
    private String onlineStatus; //设备在线状态
    private String faultStatus; // 设备故障状态 6故障，8正常
    private String status; //设备状态,0:入库 1:出库 2:服务中 3:暂停服务 4:已返厂 5:已报废
    private BigDecimal longitude; //经度
    private BigDecimal latitude; //维度
    private Date lastOnlineTime; //最后上线时间
    private Date entryTime;		//入库时间
    private Date shiftOutTime;	//出库时间
    private String activateStatus;		//激活状态：1未激活 2激活
    private Date activatedTime;		//激活时间
    private String country;		//国家
    private String province;	//省
    private String city;		//市
}
