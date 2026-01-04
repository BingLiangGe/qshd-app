package com.gizwits.lease.device.vo.page;

import java.util.List;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.gizwits.lease.device.vo.DeviceStatusLogVo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@ApiModel(value = "设备状态日志")
@JsonSerialize
@NoArgsConstructor
@AllArgsConstructor
public class DeviceStatusLogPageVo {
	@ApiModelProperty("设备状态日志列表")
	@Getter
	@Setter
	private List<DeviceStatusLogVo> list;
	
	@ApiModelProperty("页码，从1开始")
	@Getter
	@Setter
	private int pageNum; 
	
	@ApiModelProperty("页面大小")
	@Getter
	@Setter
	private int pageSize; 
	
	@ApiModelProperty("起始行")
	@Getter
	@Setter
	private int startRow;  
	
	@ApiModelProperty("末行")
	@Getter
	@Setter
	private int endRow; 
	
	@ApiModelProperty("总数")
	@Getter
	@Setter
	private long total;

	@ApiModelProperty("总页数")
	@Getter
	@Setter
	private int pages; 

}