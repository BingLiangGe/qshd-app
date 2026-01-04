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

// 条形码反馈
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("device_barcode_feedback")
public class DeviceBarcodeFeedbackDto extends Model<DeviceBarcodeFeedbackDto> implements Serializable {
	private static final long serialVersionUID = 1L;
	
	@Override
	protected Serializable pkVal() {
		return id;
	}	
			
	/** 主键ID */
	@TableId("id")
	private Integer id; 
	/** 产品ID */
	@TableField("product_id")
	private Integer productId; 
	/** 反馈角色(工厂/测试/运营) */
	@TableField("feedback_man")
	private String feedbackMan; 
	/** 提供条码(工厂/测试/运营) */
	@TableField("fb_bar_code")
	private String fbBarCode; 
	/** 搜索 */
	@TableField("search_key")
	private String searchKey; 
	/** 系统对应的bar_code */
	@TableField("sys_bar_code")
	private String sysBarCode; 
	/** snos,有可能多个 */
	@TableField("snos")
	private String snos; 
	/** 反馈时间 */
	@TableField("feedback_time")
	private String feedbackTime; 
	/** 备注 */
	@TableField("remark")
	private String remark;
	
	@Override
	public String toString() {
		return ReflectionToStringBuilder.toString( this , ToStringStyle.MULTI_LINE_STYLE);
	}	
}