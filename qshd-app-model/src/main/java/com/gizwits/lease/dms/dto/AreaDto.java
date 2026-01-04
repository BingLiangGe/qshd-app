package com.gizwits.lease.dms.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.model.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-16 13:54
 * @Description: ${Description}
 */
@Data
public class AreaDto implements Serializable {
    /**
     * 城市编码
     */
    private Integer code;
    /**
     * 城市名
     */
    private String name;
}
