package com.gizwits.lease.device.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@ApiModel(value = "条形码反馈")
@JsonSerialize
@NoArgsConstructor
@AllArgsConstructor
public class DeviceBarcodeFeedbackVo {
	
	@ApiModelProperty("主键ID")
	@Getter
	@Setter
	private Integer id;
		
	@ApiModelProperty("产品ID")
	@Getter
	@Setter
	private Integer productId;
		
	@ApiModelProperty("反馈角色(工厂/测试/运营)")
	@Getter
	@Setter
	private String feedbackMan;
		
	@ApiModelProperty("提供条码(工厂/测试/运营)")
	@Getter
	@Setter
	private String fbBarCode;
		
	@ApiModelProperty("搜索")
	@Getter
	@Setter
	private String searchKey;
		
	@ApiModelProperty("系统对应的bar_code")
	@Getter
	@Setter
	private String sysBarCode;
		
	@ApiModelProperty("snos,有可能多个")
	@Getter
	@Setter
	private String snos;
		
	@ApiModelProperty("反馈时间")
	@Getter
	@Setter
	private String feedbackTime;
		
	@ApiModelProperty("备注")
	@Getter
	@Setter
	private String remark;
		
}