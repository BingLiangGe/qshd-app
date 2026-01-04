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
public class DeviceBarcodeFeedbackReportVo {
	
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
		
	@ApiModelProperty("反馈时间")
	@Getter
	@Setter
	private String feedbackTime;
		
	@ApiModelProperty("备注")
	@Getter
	@Setter
	private String remark;
		
	

	
	
	
	@ApiModelProperty("设备序列号")
	@Getter
	@Setter
	private String sno;
		
	@ApiModelProperty("添加时间")
	@Getter
	@Setter
	private String ctime;
		
	@ApiModelProperty("更新时间")
	@Getter
	@Setter
	private String utime;
		
	@ApiModelProperty("设备名称")
	@Getter
	@Setter
	private String name;
		
	@ApiModelProperty("MAC地址,通讯用")
	@Getter
	@Setter
	private String mac;
		
	@ApiModelProperty("设备工作状态：1在线，2离线,3:使用中,4:空闲 5:禁用 6:故障 7待机，8正常，9报警")
	@Getter
	@Setter
	private String workStatus;
		
	@ApiModelProperty("在线状态，1在线，2离线")
	@Getter
	@Setter
	private String onlineStatus;
		
	@ApiModelProperty("设备状态,0:入库 1:出库 2:服务中 3:暂停服务 4:已返厂 5:已报废 6:待入库(信息不完整)")
	@Getter
	@Setter
	private String status;
		
	@ApiModelProperty("经度")
	@Getter
	@Setter
	private java.math.BigDecimal longitude;
		
	@ApiModelProperty("维度")
	@Getter
	@Setter
	private java.math.BigDecimal latitude;
		
	@ApiModelProperty("最后上线时间")
	@Getter
	@Setter
	private String lastOnlineTime;	
}