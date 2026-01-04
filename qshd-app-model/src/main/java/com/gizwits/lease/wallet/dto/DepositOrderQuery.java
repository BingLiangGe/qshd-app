package com.gizwits.lease.wallet.dto;

import javax.validation.constraints.NotNull;

public class DepositOrderQuery {

	@NotNull
	private Integer feeStandardId;

	public Integer getFeeStandardId() {
		return feeStandardId;
	}

	public void setFeeStandardId(Integer feeStandardId) {
		this.feeStandardId = feeStandardId;
	}
}
