package com.gizwits.lease.user.dto;

import javax.validation.constraints.NotNull;


public class RealNameAuthenticationDto {
	/**
	 * 身份证号码
	 */
	@NotNull(message = "身份证号不能为空")
	private String cardNo;
	/**
	 * 用户名
	 */
	@NotNull(message = "姓名不能为空")
	private String name;
	/**
	 * 美团骑⼠标识
	 */
	private String mtDriverId;
	/**
	 * 日志标识
	 */
	private String tid;

	public String getMtDriverId() {
		return mtDriverId;
	}

	public void setMtDriverId(String mtDriverId) {
		this.mtDriverId = mtDriverId;
	}

	public String getCardNo() {
		return cardNo;
	}

	public void setCardNo(String cardNo) {
		this.cardNo = cardNo;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getTid() {
		return tid;
	}

	public void setTid(String tid) {
		this.tid = tid;
	}

	@Override
	public String toString() {
		return "RealNameAuthenticationDto{" +
				"cardNo='" + cardNo + '\'' +
				", name='" + name + '\'' +
				", mtDriverId='" + mtDriverId + '\'' +
				'}';
	}
}