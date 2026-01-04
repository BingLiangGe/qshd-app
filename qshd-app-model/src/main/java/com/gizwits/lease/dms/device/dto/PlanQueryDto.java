package com.gizwits.lease.dms.device.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * dms后台采购计划查询Dto
 */
@Data
public class PlanQueryDto implements Serializable {

    /**
     * 计划名称
     */
    private String planName;

    /**
     *供应商id
     */
    private Integer supplierId;

    /**
     * 申请人名称
     */
    private String userName;

    /**
     * 审批状态
     * DmsPlanStatus 枚举
     */
    private Integer status;

    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    /**
     * 仓库id
     */
    private Integer depoId;

}
