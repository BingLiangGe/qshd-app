package com.gizwits.lease.device.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 电池柜门
 * </p>
 *
 * @author micheal
 * @since 2018-10-25
 */
@TableName("device_ext_cabinet_door")
public class DeviceExtCabinetDoor extends Model<DeviceExtCabinetDoor> {

	private static final long serialVersionUID = 1L;

	/**
	 * 电池柜设备序列号
	 */
	@TableId("mac")
	private String mac;
	/**
	 * 门编号
	 */
	private Integer serial;

	/**
	 * 单元仓软件版本编号
	 */
	private Integer ver;


	/**
	 * 站点名称
	 */
	private String name;

	/**
	 * 禁用的状态：0启用，1禁用
	 */
	@TableField("door_enable")
	private Integer doorEnable;



	/**
	 * 禁用的状态：0关闭false，1打开true
	 */
	@TableField("door_if_open")
	private  Boolean  door_if_open;

    /**
     * 更新时间
     */
	private Date utime;

	/**
	 * 电池条码
	 */
	@TableField("barsn")
	private String barSn;
	/**
	 * 电池锁状态    0=已锁上    1=已打开
	 */
	@TableField("battery_lock")
	private Integer batteryLock;
	/**
	 * 行程开关锁状态  0=已锁上    1=已打开
	 */
	@TableField("stroke_lock")
	private Integer strokeLock;
	/**
	 * 单元仓门锁状态    0=已关上    1=已打开
	 */
	@TableField("door_lock")
	private Integer doorLock;

	/**
	 * 电池电量信息
	 */
	@TableField("electricity")
	private Integer electricity;

	/**
	 * 电池信息更新时间
	 */
	@TableField("barutime")
	private Date barutime;

	/**
	 *仓门充电是否开启
	 */
	@TableField("charge_enable")
	private boolean chargeEnable;


	/**
	 * 电池数据操作来源
	 */
	@TableField("opt_battery_type")
	private Integer barsnOptType;

	/**
	 * 电池数据操作来源
	 */
	@TableField("barsn_operation")
	private String barsnOperation;

	@TableField("bar_chip_highest_temp")
	private Integer batteryChipHighestTempture;

	/**
	 * 是否删除0，否；1，是
	 */
	@TableField("is_deleted")
	private Integer isDeleted;

	/**
	 *  仓门禁用原因
	 */
	private String reason;

	public void setMac(String mac) {
		this.mac = mac;
	}

	public String getMac() {
		return mac;
	}

	public Integer getSerial() {
		return serial;
	}

	public void setSerial(Integer serial) {
		this.serial = serial;
	}

	public Integer getDoorEnable() {
		return doorEnable;
	}

	public void setDoorEnable(Integer doorEnable) {
		this.doorEnable = doorEnable;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getName() {
		return name;
	}

	public Date getUtime() {
		return utime;
	}

	public void setUtime(Date utime) {
		this.utime = utime;
	}

	public void setVer(Integer ver) {
		this.ver = ver;
	}

	public Integer getVer() {
		return ver;
	}

	public void setBarSn(String barSn) {
		this.barSn = barSn;
	}

	public void setElectricity(Integer electricity) {
		this.electricity = electricity;
	}

	public void setBarutime(Date barutime) {
		this.barutime = barutime;
	}

	public String getBarSn() {
		return barSn;
	}

	public Integer getElectricity() {
		return electricity;
	}

	public Date getBarutime() {
		return barutime;
	}


	public void setChargeEnable(boolean chargeEnable) {
		this.chargeEnable = chargeEnable;
	}

	public boolean isChargeEnable() {
		return chargeEnable;
	}

	public void setBarsnOptType(Integer barsnOptType) {
		this.barsnOptType = barsnOptType;
	}

	public Integer getBarsnOptType() {
		return barsnOptType;
	}

	public void setBarsnOperation(String barsnOperation) {
		this.barsnOperation = barsnOperation;
	}

	public String getBarsnOperation() {
		return barsnOperation;
	}


	public void setDoor_if_open(Boolean door_if_open) {
		this.door_if_open = door_if_open;
	}

	public Boolean isDoor_if_open() {
		return door_if_open;
	}

	public void setBatteryChipHighestTempture(Integer batteryChipHighestTempture) {
		this.batteryChipHighestTempture = batteryChipHighestTempture;
	}

	public Integer getBatteryChipHighestTempture() {
		return batteryChipHighestTempture;
	}

	public void setIsDeleted(Integer isDeleted) {
		this.isDeleted = isDeleted;
	}

	public Integer getIsDeleted() {
		return isDeleted;
	}


	@Override
	protected Serializable pkVal() {
		return this.mac;
	}

	public Integer getBatteryLock() {
		return batteryLock;
	}

	public void setBatteryLock(Integer batteryLock) {
		this.batteryLock = batteryLock;
	}

	public Integer getStrokeLock() {
		return strokeLock;
	}

	public void setStrokeLock(Integer strokeLock) {
		this.strokeLock = strokeLock;
	}

	public Integer getDoorLock() {
		return doorLock;
	}

	public void setDoorLock(Integer doorLock) {
		this.doorLock = doorLock;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	@Override
	public String toString() {
		return "DeviceExtCabinetDoor{" +
				"mac='" + mac + '\'' +
				", serial=" + serial +
				", ver=" + ver +
				", name='" + name + '\'' +
				", doorEnable=" + doorEnable +
				", door_if_open=" + door_if_open +
				", utime=" + utime +
				", barSn='" + barSn + '\'' +
				", batteryLock=" + batteryLock +
				", strokeLock=" + strokeLock +
				", doorLock=" + doorLock +
				", electricity=" + electricity +
				", barutime=" + barutime +
				", chargeEnable=" + chargeEnable +
				", barsnOptType=" + barsnOptType +
				", barsnOperation='" + barsnOperation + '\'' +
				", batteryChipHighestTempture=" + batteryChipHighestTempture +
				", isDeleted=" + isDeleted +
				", reason='" + reason + '\'' +
				'}';
	}
}
