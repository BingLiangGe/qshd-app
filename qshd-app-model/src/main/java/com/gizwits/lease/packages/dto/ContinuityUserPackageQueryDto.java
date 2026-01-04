package com.gizwits.lease.packages.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gizwits.boot.annotation.Query;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ContinuityUserPackageQueryDto {

//	private String orderNo;
//	private Integer status;
	private Integer userId;
	private String province;
	private String city;
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date startTime;
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date endTime;
	private String userName;
	private String userMobile;

	@JsonIgnore
	@Query(field = "user_id", operator = Query.Operator.in)
	private List<Integer> ids;


}
