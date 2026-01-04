package com.gizwits.lease.device.dto;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 设备状态日志
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("device_status_log")
public class DeviceStatusLogDto extends Model<DeviceStatusLogDto> implements Serializable {
	private static final long serialVersionUID = 1L;
	
	@Override
	protected Serializable pkVal() {
		return logId;
	}	
			
	/** 主键ID */
	@TableId("log_id")
	private Integer logId = null; 
	/** 所属产品 */
	@TableField("product_id")
	private Integer productId; 
	/** 状态分类:0:机器上报,1:用户操作 */
	@TableField("status_type")
	private Integer statusType; 
	/** 设备序列号 */
	@TableField("sno")
	private String sno; 
	/** MAC地址 */
	@TableField("mac")
	private String mac; 
	/** 设备条码 */
	@TableField("bar_code")
	private String barCode; 
	/** 旧状态 */
	@TableField("status_old")
	private Integer statusOld; 
	/** 新状态 */
	@TableField("status_new")
	private Integer statusNew; 
	/** 创建时间 */
	@TableField("create_time")
	private String createTime; 
	/** 备注 */
	@TableField("remark")
	private String remark;
	
	@Override
	public String toString() {
		return ReflectionToStringBuilder.toString( this , ToStringStyle.MULTI_LINE_STYLE);
	}	
}