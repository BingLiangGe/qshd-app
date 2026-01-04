package com.gizwits.lease.device.vo;

import java.util.Map;
import java.util.Set;

import com.gizwits.lease.device.entity.DeviceExtBattery;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CabinetBatteryInfoDto {
	Set<String> cabinetSnos;
	Map<String, DeviceExtBattery> barCodeMapAll;
}
