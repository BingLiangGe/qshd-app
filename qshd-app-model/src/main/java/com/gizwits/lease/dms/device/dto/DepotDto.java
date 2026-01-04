package com.gizwits.lease.dms.device.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 仓库查询Dto
 */
@Data
public class DepotDto implements Serializable{

    /**
     * 0总仓 1分仓
     */
    private Integer type;

}
