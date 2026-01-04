package com.gizwits.lease.dms.device.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.model.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-15 18:08
 * @Description: ${Description}
 */
@Data
public class BatteryUpdateDto implements Serializable {

    private String barCode;
    private Integer cabinetIndex;
    private String orderNo;
    private Integer  origin;



}
