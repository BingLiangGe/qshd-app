package com.gizwits.lease.device.dto;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 条形码反馈
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeviceBarcodeFeedbackReportDto implements Serializable {
	private static final long serialVersionUID = 1L;	
	
	private Integer productId;  	/** 产品ID */	
	private String feedbackMan; 	/** 反馈角色(工厂/测试/运营) */	
	private String fbBarCode; 		/** 提供条码(工厂/测试/运营) */	
	private String searchKey; 		/** 搜索 */	
	private String sysBarCode; 		/** 系统对应的bar_code */	
	private String feedbackTime; 	/** 反馈时间 */	
	private String remark;			/** 备注 */

	private String sno;						/** 设备序列号 */
	private String ctime;					/** 添加时间 */
	private String utime;					/** 更新时间 */
	private String name;					/** 设备名称 */
	private String mac;						/** MAC地址,通讯用 */
	private Integer workStatus;				/** 设备工作状态：1在线，2离线,3:使用中,4:空闲 5:禁用 6:故障 7待机，8正常，9报警 */
	private Integer onlineStatus;			/** 在线状态，1在线，2离线 */
	private Integer status;					/** 设备状态,0:入库 1:出库 2:服务中 3:暂停服务 4:已返厂 5:已报废 6:待入库(信息不完整) */
	private java.math.BigDecimal longitude;	/** 经度 */
	private java.math.BigDecimal latitude;	/** 维度 */
	private String lastOnlineTime;			/** 最后上线时间 */

	@Override
	public String toString() {
		return ReflectionToStringBuilder.toString( this , ToStringStyle.MULTI_LINE_STYLE);
	}	
}