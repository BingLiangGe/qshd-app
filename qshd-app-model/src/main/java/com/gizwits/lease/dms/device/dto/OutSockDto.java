package com.gizwits.lease.dms.device.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 出库DTO
 */
@Data
public class OutSockDto {
    //批次列表
    private String[] batchs;

    //出库类型
    private Integer type;

    //接受方
    private Integer receiving;

    //电池条码数组
    private String[] braCodes;



    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    /**
     * 批次号
     */
    private String batch;

    /**
     * 创建人
     */
    private String userName;

    /**
     * 类型
     */
    private Integer queryType;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 仓库id
     */
    private Integer depotId;




}
