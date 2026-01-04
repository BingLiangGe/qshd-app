package com.gizwits.lease.device.vo;

import java.util.Map;

import com.gizwits.lease.device.entity.DeviceExtBattery;

import lombok.Data;

@Data
public class DeviceExtBateryMapVo {
	private Map<String, DeviceExtBattery> mapBarCode;
	private Map<String, DeviceExtBattery> mapSno;

	public DeviceExtBateryMapVo(Map<String, DeviceExtBattery> mbc, Map<String, DeviceExtBattery> msno) {
		this.mapBarCode = mbc;
		this.mapSno = msno;
	}

}
