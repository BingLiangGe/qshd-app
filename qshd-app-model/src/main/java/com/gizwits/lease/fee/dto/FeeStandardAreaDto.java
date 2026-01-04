package com.gizwits.lease.fee.dto;

import org.hibernate.validator.constraints.NotBlank;

public class FeeStandardAreaDto {
	@NotBlank
	private String province;
	@NotBlank
	private String city;

	public String getProvince() {
		return province;
	}

	public void setProvince(String province) {
		this.province = province;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}
}
