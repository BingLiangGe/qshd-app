package com.gizwits.lease.order.entity;

import java.io.Serializable;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;

import lombok.Data;
@Data
@TableName("order_base")
public class OrderBatteryBase extends Model<OrderBatteryBase> {

	private static final long serialVersionUID = 1L;

	@TableId("order_no")
	private String orderNo;
	@TableId("battery_sno")
	private String batterySno;
	@TableId("battery_bar_code")
	private String batteryBarCode;

	@Override
	protected Serializable pkVal() {
		return this.orderNo;
	}

}
