package com.gizwits.lease.packages.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class TimePackageOrderQueryDto {

	private String orderNo;
	private Integer status;
	private Integer userId;
	private String province;
	private String city;
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date startTime;
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date endTime;
	private String userName;
	private String userMobile;
	private Integer agent_id;

	/** 服务类型 0 单电 1 双电 */
	private Integer serviceType;

}
