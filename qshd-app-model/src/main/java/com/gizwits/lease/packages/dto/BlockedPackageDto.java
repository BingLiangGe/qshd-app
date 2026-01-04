package com.gizwits.lease.packages.dto;

public class BlockedPackageDto {
	/**
	 *  0 解冻月卡  1 冻结月卡
	 */
	private Integer isBlocked;
	/** 省 */
	private String province;
	/** 市 */
	private String city;

	public Integer getIsBlocked() {
		return isBlocked;
	}

	public void setIsBlocked(Integer isBlocked) {
		this.isBlocked = isBlocked;
	}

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
