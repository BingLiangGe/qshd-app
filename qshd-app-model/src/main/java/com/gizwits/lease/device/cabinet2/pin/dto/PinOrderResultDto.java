package com.gizwits.lease.device.cabinet2.pin.dto;

import lombok.Data;

import java.util.List;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2.pin.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-04-22 15:51
 * @Description: ${Description}
 */
@Data
public class PinOrderResultDto {

    private String cabinetMac;
    private boolean onlineResult;
    List<PinOrderListDto> orderListDtos;
}
