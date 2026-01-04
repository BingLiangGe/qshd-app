package com.gizwits.lease.dms.device.dto;

import com.baomidou.mybatisplus.annotations.TableField;
import com.gizwits.lease.model.DeviceAddressModel;
import lombok.Data;

import java.util.Date;

@Data
public class BatteryDetailDto {

    /**
     * 电池剩余百分比
     */
    private Integer batterySoc;

    /**
     * 电池健康百分比
     */
    private Integer batterySoh;

    /**
     * 电池温度
     */
    private Integer batTemp;

    /**
     * 是否丢失
     */
    private boolean isLossBat = false;

    /**
     * 是否占用
     */
    private boolean isOccupy = false;

    /**
     * 是否注销
     */
    private boolean isCancellation = false;

    /**
     * 使用时间
     */
    private String useTime;

    /**
     * 循环次数
     */
    private Integer frequency;

    /**
     * 总订单数
     */
    private Integer orders;

    /**
     * 有效订单数
     */
    private Integer validOrders;

    /**
     * 更新时间
     */
    private Date utime;

    /**
     * 首次入库时间
     */
    private Date initialTime;

    /**
     * 激活时间
     */
    private Date ctime;

    /**
     * 地址信息
     */
    private DeviceAddressModel deviceAddressModel;

    /**
     * 电池mac
     */
    private String mac;

    /**
     * 电池条码
     */
    private String barCode;

    /**
     * 是否在线
     */
    private boolean onlineStatus;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 租赁商id
     */
    private String leaseholderName;

    /**
     * 运营商name
     */
    private String operatorName;

    /**
     * 初始化批次
     */
    private String initiBatch;



}
