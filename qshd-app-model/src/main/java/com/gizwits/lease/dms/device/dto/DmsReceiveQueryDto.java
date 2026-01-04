package com.gizwits.lease.dms.device.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class DmsReceiveQueryDto implements Serializable {


    /**
     * 批次号
     */
    private String batch;

    /**
     * 创建人
     */
    private String userName;

    /**
     * 供应商id
     */
    private Integer supplierId;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 类型
     */
    private Integer type;

    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

}
