package com.gizwits.lease.order.entity;

import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 订单的电池柜扩展信息
 * </p>
 *
 * @author 
 * @since 2018-04-24
 */
@TableName("order_ext_cabinet")
public class OrderExtCabinet extends Model<OrderExtCabinet> {

    private static final long serialVersionUID = 1L;

    /**
     * 订单号
     */
    @TableId("order_no")
	private String orderNo;
    /**
     * 电池设备序列号
     */
	@TableField("battery_sno")
	private String batterySno;
    /**
     * 电池设备条码
     */
	@TableField("battery_bar_code")
	private String batteryBarCode;
    /**
     * 租借时间
     */
	@TableField("rental_time")
	private Date rentalTime;
    /**
     * 租借电池柜设备序列号
     */
	@TableField("rental_cabinet_sno")
	private String rentalCabinetSno;
    /**
     * 归还时间
     */
	@TableField("return_time")
	private Date returnTime;
    /**
     * 归还电池柜设备序列号
     */
	@TableField("return_cabinet_sno")
	private String returnCabinetSno;
    /**
     * 归还电池柜门编号
     */
	@TableField("return_door_serial")
	private Integer returnDoorSerial;

	public String getBatteryBarCode() {
		return batteryBarCode;
	}

	public void setBatteryBarCode(String batteryBarCode) {
		this.batteryBarCode = batteryBarCode;
	}

	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public String getBatterySno() {
		return batterySno;
	}

	public void setBatterySno(String batterySno) {
		this.batterySno = batterySno;
	}

	public Date getRentalTime() {
		return rentalTime;
	}

	public void setRentalTime(Date rentalTime) {
		this.rentalTime = rentalTime;
	}

	public String getRentalCabinetSno() {
		return rentalCabinetSno;
	}

	public void setRentalCabinetSno(String rentalCabinetSno) {
		this.rentalCabinetSno = rentalCabinetSno;
	}

	public Date getReturnTime() {
		return returnTime;
	}

	public void setReturnTime(Date returnTime) {
		this.returnTime = returnTime;
	}

	public String getReturnCabinetSno() {
		return returnCabinetSno;
	}

	public void setReturnCabinetSno(String returnCabinetSno) {
		this.returnCabinetSno = returnCabinetSno;
	}

	public Integer getReturnDoorSerial() {
		return returnDoorSerial;
	}

	public void setReturnDoorSerial(Integer returnDoorSerial) {
		this.returnDoorSerial = returnDoorSerial;
	}

	@Override
	protected Serializable pkVal() {
		return this.orderNo;
	}

}
