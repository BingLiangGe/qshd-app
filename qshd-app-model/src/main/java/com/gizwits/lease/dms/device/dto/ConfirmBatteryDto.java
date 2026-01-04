package com.gizwits.lease.dms.device.dto;

import lombok.Data;

import java.util.List;

@Data
public class ConfirmBatteryDto {
    private List<ScanBatteryResultDto> scanBatteryResultDtoList;
    private String isCount;
    private boolean result;
}
