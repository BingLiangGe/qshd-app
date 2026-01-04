package com.gizwits.lease.work.dto;

public class WorkOrderCountDto {

	private Integer allCount;
	private Integer initCount;
	private Integer acceptCount;
	private Integer completeCount;
	private Integer closeCount;

	public Integer getAllCount() {
		return allCount;
	}

	public void setAllCount(Integer allCount) {
		this.allCount = allCount;
	}

	public Integer getInitCount() {
		return initCount;
	}

	public void setInitCount(Integer initCount) {
		this.initCount = initCount;
	}

	public Integer getAcceptCount() {
		return acceptCount;
	}

	public void setAcceptCount(Integer acceptCount) {
		this.acceptCount = acceptCount;
	}

	public Integer getCompleteCount() {
		return completeCount;
	}

	public void setCompleteCount(Integer completeCount) {
		this.completeCount = completeCount;
	}

	public Integer getCloseCount() {
		return closeCount;
	}

	public void setCloseCount(Integer closeCount) {
		this.closeCount = closeCount;
	}
}
