package com.gizwits.lease.boliwei;

import lombok.Data;

@Data
public class BoliweiCtrlStateRParam {

	public static final String RESULT_SUCCESS = "success";
	public static final String RESULT_FAILURE = "failure";
	public static final String RESULT_STAT = "stat";
	public static final String RESULT_ERROR = "error";

	// 执行结果
	private String result;
	// 执行过程类型
	private String type;
	// 执行过程相关的门编号
	private Integer index;
	// 执行过程相关的电池条码
	private String sn;

}
