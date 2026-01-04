package com.gizwits.lease.device.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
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
public class DeviceStatusLogVo {
	
	@ApiModelProperty("主键ID")
	@Getter
	@Setter
	private Integer logId;
		
	@ApiModelProperty("所属产品")
	@Getter
	@Setter
	private Integer productId;
		
	@ApiModelProperty("状态分类:0:机器上报,1:用户操作")
	@Getter
	@Setter
	private Integer statusType;
		
	@ApiModelProperty("设备序列号")
	@Getter
	@Setter
	private String sno;
		
	@ApiModelProperty("MAC地址")
	@Getter
	@Setter
	private String mac;
		
	@ApiModelProperty("设备条码")
	@Getter
	@Setter
	private String barCode;
		
	@ApiModelProperty("旧状态")
	@Getter
	@Setter
	private Integer statusOld;
		
	@ApiModelProperty("新状态")
	@Getter
	@Setter
	private Integer statusNew;
		
	@ApiModelProperty("创建时间")
	@Getter
	@Setter
	private String createTime;
		
	@ApiModelProperty("备注")
	@Getter
	@Setter
	private String remark;
		
}