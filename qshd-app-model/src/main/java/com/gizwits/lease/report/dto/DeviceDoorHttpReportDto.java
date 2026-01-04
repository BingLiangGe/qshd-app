package com.gizwits.lease.report.dto;


import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;
import java.util.Objects;

/**
 * <p>
 * 
 * </p>
 *
 * @author zsy
 * @since 2019-07-22
 */
public class DeviceDoorHttpReportDto  {

	/**
	 * 自增id
	 */
	private Integer id;
    /**
     * 柜子mac
     */
	private String mac;
    /**
     * 柜子仓门
     */
	private String door;
    /**
     * 电池条码
     */
	private String barcode;
    /**
     * 突变类型  1代表CAN存在，0代表CAN通讯不上
     */
	private Object changeType;
    /**
     * 电池类型   0  无 -> 有;
	 * 1  有 -> 无;
	 * 2  有 -> 有
	 * 3   无 -> 无
     */
	private Object batteryType;
    /**
     * 连接类型   0  无 -> 有;
	 * 1  有 -> 无;
	 * 2  有 -> 有
	 * 3   无 -> 无
     */
	private Object connectType;
    /**
     * 行程开关类型   0  无 -> 有;
	 * 1  有 -> 无;
	 * 2  有 -> 有
	 * 3   无 -> 无
     */
	private Object switchType;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date beginTime;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date endTime;

	/** 站点名称 */
	private String name;

	/** 单元仓禁用的状态：0启用，1禁用 */
	private Object doorEnable;

	/** 仓门状态  0  关
	 1  开  */
	private Object doorType;

	/** 单元仓的的版本号 */
	private Integer ver;
	/**
	 * 流程突变
	 */
	private Integer inorder;
	/**
	 * 流程突变时候的订单号信息，幸云反馈拿不到此数据，保留字段
	 */
	private String orderNo;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date ctime;

	/** 柜子版本 */
	private String version;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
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

	public String getBarcode() {
		return barcode;
	}

	public void setBarcode(String barcode) {
		this.barcode = barcode;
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

	public Date getBeginTime() {
		return beginTime;
	}

	public void setBeginTime(Date beginTime) {
		this.beginTime = beginTime;
	}

	public Date getEndTime() {
		return endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Object getDoorType() {
		return doorType;
	}

	public void setDoorType(Object doorType) {
		this.doorType = doorType;
	}

	public Integer getVer() {
		return ver;
	}

	public void setVer(Integer ver) {
		this.ver = ver;
	}

	public Object getDoorEnable() {
		return doorEnable;
	}

	public void setDoorEnable(Object doorEnable) {
		this.doorEnable = doorEnable;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public String getVersion() {
		return version;
	}

	public void setVersion(String version) {
		this.version = version;
	}

	public Integer getInorder() {
		return inorder;
	}

	public void setInorder(Integer inorder) {
		this.inorder = inorder;
	}

	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}
}
