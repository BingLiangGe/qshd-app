package com.gizwits.lease.packages.dto;

import javax.validation.constraints.NotNull;

/**
 * @Author: zhousy
 * @CreateTime: 2020-05-13
 * @Description:
 */
public class OpenCityPackageAddDto {
	@NotNull
	private String cityType;
	private Integer num = 31;
//	private Integer promotionId;

	public String getCityType() {
		return cityType;
	}

	public void setCityType(String cityType) {
		this.cityType = cityType;
	}

	public Integer getNum() {
		return num;
	}

	public void setNum(Integer num) {
		this.num = num;
	}

}
