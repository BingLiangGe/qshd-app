package com.gizwits.lease.work.dto;

import org.hibernate.validator.constraints.NotEmpty;

import java.util.List;

public class WorkOrderTransformDto {

	@NotEmpty
	private List<String> deviceAlarmIds;

	public List<String> getDeviceAlarmIds() {
		return deviceAlarmIds;
	}

	public void setDeviceAlarmIds(List<String> deviceAlarmIds) {
		this.deviceAlarmIds = deviceAlarmIds;
	}
}
