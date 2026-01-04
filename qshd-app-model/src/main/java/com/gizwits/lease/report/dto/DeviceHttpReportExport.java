package com.gizwits.lease.report.dto;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 电池设备HTTP上报
 * </p>
 *
 * @author fuzball
 * @since 2018-10-25
 */
public class DeviceHttpReportExport implements Serializable {

    private static final long serialVersionUID = 1L;

	/** 站点名称 */
	private String name;
	/**
	 * 柜子mac
	 */
	private String mac;
	/**
	 * 柜子仓门
	 */
	private String door;
	/**
	 * 柜子地址
	 */
	private String address;
	/**
	 * 电池条码
	 */
	private String barcode;
	/**
	 * 创建时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date ctime;

	/**
	 * 突变类型 0  无 -> 有;
	 * 1  有 -> 无;
	 * 2  有 -> 有  3   无 -> 无
	 */
	private Object changeType;
	/**
	 * 电池类型  0  无 -> 有;
	 * 1  有 -> 无;
	 * 2  有 -> 有
	 * 3  有 -> 无
	 */
	private Object batteryType;
	/**
	 * 连接类型  0  无 -> 有;
	 * 1  有 -> 无;
	 * 2  有 -> 有
	 * 3  有 -> 无
	 */
	private Object connectType;
	/**
	 * 行程开关类型  0  无 -> 有;
	 * 1  有 -> 无;
	 * 2  有 -> 有
	 * 3  有 -> 无
	 */
	private Object switchType;

	/** 单元仓禁用的状态：0启用，1禁用 */
	private Object doorEnable;
	/** 仓门状态 0 关闭  1 开启 */
	private Object doorType;
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getMac() {
		return mac;
	}

	public void setMac(String mac) {
		this.mac = mac;
	}

	public String getDoor() {
		return door;
	}

	public void setDoor(String door) {
		this.door = door;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getBarcode() {
		return barcode;
	}

	public void setBarcode(String barcode) {
		this.barcode = barcode;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public Object getChangeType() {
		return changeType;
	}

	public void setChangeType(Object changeType) {
		this.changeType = changeType;
	}

	public Object getBatteryType() {
		return batteryType;
	}

	public void setBatteryType(Object batteryType) {
		this.batteryType = batteryType;
	}

	public Object getConnectType() {
		return connectType;
	}

	public void setConnectType(Object connectType) {
		this.connectType = connectType;
	}

	public Object getSwitchType() {
		return switchType;
	}

	public void setSwitchType(Object switchType) {
		this.switchType = switchType;
	}

	public Object getDoorEnable() {
		return doorEnable;
	}

	public void setDoorEnable(Object doorEnable) {
		this.doorEnable = doorEnable;
	}

	public Object getDoorType() {
		return doorType;
	}

	public void setDoorType(Object doorType) {
		this.doorType = doorType;
	}
}
