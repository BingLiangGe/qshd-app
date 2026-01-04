package com.gizwits.lease.work.dto;

import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.NotNull;

public class WorkOrderTransferDto {
	@NotBlank
	private String id;
	@NotNull
	private Integer maintainerId;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Integer getMaintainerId() {
		return maintainerId;
	}

	public void setMaintainerId(Integer maintainerId) {
		this.maintainerId = maintainerId;
	}
}
