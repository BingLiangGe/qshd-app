package com.gizwits.lease.dms.device.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 上传图片dto
 */
@Data
public class PlanImgDto implements Serializable{
    private Integer planId;
    private Integer type;
    private Integer imgId;
}
