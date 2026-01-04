package com.gizwits.lease.device.entity;

import lombok.Data;

import java.util.Date;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.entity
 * @Author: Micheal.chen
 * @CreateTime: 2018-11-22 20:17
 * @Description: ${Description}
 */
@Data
public class DeviceCabinetLowBaterryInfo {


    /**
     * 预警时间
     */
    private Date warningTime;
    /**
     * 电柜站点名称
     */
    private String cabinetName;

    /**
     * 电柜地址
     */
    private String cabinetAddress;


    /**
     * 剩余电池数
     */
    private String remaining;

    /**
     * 可借电池数
     */
    private String  borrowAvail;


}
