package com.gizwits.lease.refund.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 上传图片dto
 */
@Data
public class RefundLossImgDto implements Serializable{
    private Integer lossRecordId;
    private Integer type;
    private Integer imgId;
}
