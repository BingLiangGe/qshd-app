package com.gizwits.lease.device.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * 等待时长查询dto
 */
@Data
public class DeviceWaitTimeQueryDto {
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String endTime;
    /** 1 正序 0 倒叙 */
    private Integer isAsc;

    /** 排序字段 */
    private String orderByF;

    /** 柜子sno */
    private String sno;

    /** 站点名 */
    private String name;

    /** 等待时长最小（分钟） */
    private Integer waitTimeMin;

    /** 等待时长最大（分钟） */
    private Integer waitTimeMax;

    /** 柜子累计次数（最小） */
    private Integer waitCountMin;

    /** 柜子累计次数（最大） */
    private Integer waitCountMax;

    /** 0 导出用户时长记录  1 导出用户时长统计数据 */
    private Integer type;



}
