package com.gizwits.lease.dms.device.dto;


import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ScanBatteryResultDto {


    String barCode;
    boolean result;
    String failDesc;
    String isCount;

}
