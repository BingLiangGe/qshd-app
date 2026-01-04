package com.gizwits.lease.work.dto;

public class WorkOrderOperationInfo {

	private Integer handlerId;
	private String handlerName;
	private Integer launchAreaId;
	private String launchAreaName;
	private Integer maintainerId;
	private String maintainerName;

	public Integer getHandlerId() {
		return handlerId;
	}

	public void setHandlerId(Integer handlerId) {
		this.handlerId = handlerId;
	}

	public String getHandlerName() {
		return handlerName;
	}

	public void setHandlerName(String handlerName) {
		this.handlerName = handlerName;
	}

	public Integer getLaunchAreaId() {
		return launchAreaId;
	}

	public void setLaunchAreaId(Integer launchAreaId) {
		this.launchAreaId = launchAreaId;
	}

	public String getLaunchAreaName() {
		return launchAreaName;
	}

	public void setLaunchAreaName(String launchAreaName) {
		this.launchAreaName = launchAreaName;
	}

	public Integer getMaintainerId() {
		return maintainerId;
	}

	public void setMaintainerId(Integer maintainerId) {
		this.maintainerId = maintainerId;
	}

	public String getMaintainerName() {
		return maintainerName;
	}

	public void setMaintainerName(String maintainerName) {
		this.maintainerName = maintainerName;
	}
}
