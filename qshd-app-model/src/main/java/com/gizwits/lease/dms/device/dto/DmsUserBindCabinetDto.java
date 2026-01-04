package com.gizwits.lease.dms.device.dto;

import lombok.Data;

@Data
public class DmsUserBindCabinetDto {
    private Integer userId;

    private long begin;
    private long pageSize;

    /**
     * 站点名称
     */
    private String name;

    /**
     * 可还电池数
     */
    private Integer repayAvail;

    /**
     * 电池数据
     */
    private Integer batterys;

    /**
     * 禁用数
     */
    private Integer doorEnable;

    /**
     * 在线状态
     */
    private Integer onlineStatus;

    /** 省 */
    private String province;

    /** 市 */
    private String city;

    /** 区 */
    private String area;

}
