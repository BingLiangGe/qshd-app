package com.gizwits.lease.dms.device.dto;

import com.baomidou.mybatisplus.annotations.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.model.device.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-16 15:09
 * @Description: ${Description}
 */
@Data
public class BatteryForQueryDto implements Serializable {
    private String userName;
    private String cabinetMac;
    private String barCode;
    List<Integer> status;

    private String[] barCodes;

    /**
     * 是否注销
     */
    private Boolean isCancellation;

    /**
     * 注销原因
     */
    private String reasons;

    /**
     *注销时间
     */
    private Date cancellationTime;

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间开始结束
     */
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date startTime;

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date endTime;

    /**
     * 创建时间全部
     */
    private String whole;

    /**
     * 更新时间全部
     */
    private String utimeWhole;

    /**
     * 首次入库时间全部
     */
    private String initialWhole;

    /**
     * 更新时间开始结束
     */
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date startUtimeTime;

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date endUtimeTime;


    /**
     * 首次入库开始时间结束
     */
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date startInitialTime;

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date endInitialTime;


    private long begin;
    private long pageSize;

    private Integer userId;

    private List<Integer> ids;

    private Integer batteryStatus;

}
