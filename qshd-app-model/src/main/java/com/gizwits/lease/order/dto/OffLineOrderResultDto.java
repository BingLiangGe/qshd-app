package com.gizwits.lease.order.dto;

import lombok.Data;

import java.util.List;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.order.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-04-12 17:29
 * @Description: ${Description}
 */
@Data
public class OffLineOrderResultDto {
    private String cabinetMac;
    private List<OffLineOrderDto> offLineOrderList;
}
