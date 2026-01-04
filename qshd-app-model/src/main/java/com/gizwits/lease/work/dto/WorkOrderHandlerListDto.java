package com.gizwits.lease.work.dto;

import javax.validation.constraints.NotNull;

public class WorkOrderHandlerListDto {

	@NotNull
	private Integer type;

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}
}
