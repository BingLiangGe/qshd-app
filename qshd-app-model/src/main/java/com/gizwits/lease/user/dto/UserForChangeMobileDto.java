package com.gizwits.lease.user.dto;

import javax.validation.constraints.NotNull;

import lombok.Data;

public class UserForChangeMobileDto {
	@NotNull
	private String mobile;

	@NotNull
	private String smsCode; //短信验证码

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getSmsCode() {
		return smsCode;
	}

	public void setSmsCode(String smsCode) {
		this.smsCode = smsCode;
	}
}
