package com.gizwits.lease.work.dto;

public class WorkOrderMaintainerListDto {

	private Integer handlerId;
	private Integer launchAreaId;
	private String keyword;

	public Integer getHandlerId() {
		return handlerId;
	}

	public void setHandlerId(Integer handlerId) {
		this.handlerId = handlerId;
	}

	public Integer getLaunchAreaId() {
		return launchAreaId;
	}

	public void setLaunchAreaId(Integer launchAreaId) {
		this.launchAreaId = launchAreaId;
	}

	public String getKeyword() {
		return keyword;
	}

	public void setKeyword(String keyword) {
		this.keyword = keyword;
	}
}
