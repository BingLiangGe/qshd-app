package com.gizwits.lease.work.dto;

import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.NotNull;
import java.util.List;

public class WorkOrderAllotDto {
	@NotEmpty
	private List<String> ids;

	@NotNull
	private Integer maintainerId;

	public List<String> getIds() {
		return ids;
	}

	public void setIds(List<String> ids) {
		this.ids = ids;
	}

	public Integer getMaintainerId() {
		return maintainerId;
	}

	public void setMaintainerId(Integer maintainerId) {
		this.maintainerId = maintainerId;
	}
}
