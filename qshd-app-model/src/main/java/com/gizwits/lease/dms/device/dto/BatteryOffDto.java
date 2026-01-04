package com.gizwits.lease.dms.device.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 *
 */
@Data
public class BatteryOffDto implements Serializable {

    /**
     * 电池条码
     */
    private String barCode;

    /**
     * 注销原因
     */
    private String reasons;

    /**
     * 是否注销
     */
    private Boolean isCancellation;




}
