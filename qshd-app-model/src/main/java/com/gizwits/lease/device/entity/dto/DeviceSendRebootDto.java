package com.gizwits.lease.device.entity.dto;

import lombok.Data;

import java.util.List;

//TODO 下发柜子设备重启指令Dto
@Data
public class DeviceSendRebootDto {

    private List<String> snos;
    private Integer level;
    private Boolean all = false;

}
