package com.gizwits.lease.dms.dto;

import lombok.Data;

/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.model.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-19 11:55
 * @Description: ${Description}
 */
@Data
public class UserBindCabinetDto {

    private Integer user_id;
    private String[] cabinetSnos;
    private boolean isBindCabinet;
}
