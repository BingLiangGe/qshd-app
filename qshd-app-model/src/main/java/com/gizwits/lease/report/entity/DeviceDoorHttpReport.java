package com.gizwits.lease.report.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author fuzball
 * @since 2020-04-29
 */
@TableName("device_door_http_report")
public class DeviceDoorHttpReport extends Model<DeviceDoorHttpReport> {

    private static final long serialVersionUID = 1L;

    /**
     * 自增id
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 柜子mac
     */
	private String mac;
    /**
     * 站点名称
     */
	private String name;
    /**
     * 柜子仓门
     */
	private String door;
    /**
     * 电池条码
     */
	private String barcode;
    /**
     * 创建时间
     */
	private Date ctime;
    /**
     * 修改时间
     */
	private Date utime;
    /**
     * 突变类型  1代表CAN存在，0代表CAN通讯不上
     */
	@TableField("change_type")
	private Integer changeType;
    /**
     * 电池类型  0  无 -> 有;
1  有 -> 无;
2  有 -> 有  3   无 -> 无
     */
	@TableField("battery_type")
	private Integer batteryType;
    /**
     * 连接类型  0  无 -> 有;
1  有 -> 无;
2  有 -> 有 3   无 -> 无
     */
	@TableField("connect_type")
	private Integer connectType;
    /**
     * 行程开关类型  0  无 -> 有;
1  有 -> 无;
2  有 -> 有 3   无 -> 无
     */
	@TableField("switch_type")
	private Integer switchType;
    /**
     * 禁用的状态：0启用，1禁用
     */
	@TableField("door_enable")
	private Integer doorEnable;
    /**
     * 仓门状态 0 关闭  1 开启
     */
	@TableField("door_type")
	private Integer doorType;
    /**
     * 单元仓版本号
     */
	@TableField("door_ver")
	private Integer doorVer;
    /**
     * 流程突变  1 在订单流程  0 非订单流程
     */
	private Integer inorder;
    /**
     * 流程突变时候的订单号信息，幸云反馈拿不到此数据，保留字段
     */
	@TableField("order_no")
	private String orderNo;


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

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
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

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public Date getUtime() {
		return utime;
	}

	public void setUtime(Date utime) {
		this.utime = utime;
	}

	public Integer getChangeType() {
		return changeType;
	}

	public void setChangeType(Integer changeType) {
		this.changeType = changeType;
	}

	public Integer getBatteryType() {
		return batteryType;
	}

	public void setBatteryType(Integer batteryType) {
		this.batteryType = batteryType;
	}

	public Integer getConnectType() {
		return connectType;
	}

	public void setConnectType(Integer connectType) {
		this.connectType = connectType;
	}

	public Integer getSwitchType() {
		return switchType;
	}

	public void setSwitchType(Integer switchType) {
		this.switchType = switchType;
	}

	public Integer getDoorEnable() {
		return doorEnable;
	}

	public void setDoorEnable(Integer doorEnable) {
		this.doorEnable = doorEnable;
	}

	public Integer getDoorType() {
		return doorType;
	}

	public void setDoorType(Integer doorType) {
		this.doorType = doorType;
	}

	public Integer getDoorVer() {
		return doorVer;
	}

	public void setDoorVer(Integer doorVer) {
		this.doorVer = doorVer;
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

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
