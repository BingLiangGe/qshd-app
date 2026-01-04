package com.gizwits.lease.electricvehicle.entity.dto;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 返点记录实体Dto
 */
@Data
public class RegressionStatisticsDto {

    /**
     * 返点月份
     */
    private Date month;

    /**
     * 车辆总数
     */
    private Integer totalVehicle;

    /**
     * 使用车辆总数
     */
    private Integer totalUsage;

    /**
     * 返点车辆总数
     */
    private Integer returnTotalVehicle;

    /**
     * 返点状态
     */
    private Integer status;

    /**
     *商户id
     */
    private Integer enterpriseId;

    /**
     * 商户名
     */
    private String affiliatedEnterprises;

    /**
     * 车架号
     */
    private String frameNumber;

    /**
     * 车牌号
     */
    private String licensePlateNumber;

    /**
     * 手机
     */
    private String mobile;

    /**
     * 用户Name
     */
    private String userName;

    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    private String mt;

    /**
     * 用户id
     */
    private Integer userId;

}
