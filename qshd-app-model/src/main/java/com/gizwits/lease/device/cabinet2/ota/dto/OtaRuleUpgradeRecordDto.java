package com.gizwits.lease.device.cabinet2.ota.dto;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;

import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author zsy
 * @since 2020-05-08
 */
public class OtaRuleUpgradeRecordDto {

    /**
     * 主键
     */
	private Integer id;
    /**
     * 升级规则编号
     */
	private String ruleSno;
	/**
	 * ota升级包id
	 */
	private Integer otaPackageId;
    /**
     * 柜子mac
     */
	private String cabinetMac;
    /**
     * 柜子sno
     */
	private String cabinetSno;
    /**
     * 站点名
     */
	private String cabinetName;
    /**
     * 升级状态 0 未升级；1 升级失败；2 升级成功
     */
	private Integer upgradeStatus;
	@JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
	Date beginTime;

	@JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
	Date endTime;

	/** 升级包版本号 */
	private Integer version;

	/** 成功仓门数 */
	private Integer successDoor;

	/** 失败仓门数 */
	private Integer failDoor;

	/** 省 */
	private String province;

	/** 市 */
	private String city;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getRuleSno() {
		return ruleSno;
	}

	public void setRuleSno(String ruleSno) {
		this.ruleSno = ruleSno;
	}

	public Integer getOtaPackageId() {
		return otaPackageId;
	}

	public void setOtaPackageId(Integer otaPackageId) {
		this.otaPackageId = otaPackageId;
	}

	public String getCabinetMac() {
		return cabinetMac;
	}

	public void setCabinetMac(String cabinetMac) {
		this.cabinetMac = cabinetMac;
	}

	public String getCabinetSno() {
		return cabinetSno;
	}

	public void setCabinetSno(String cabinetSno) {
		this.cabinetSno = cabinetSno;
	}

	public String getCabinetName() {
		return cabinetName;
	}

	public void setCabinetName(String cabinetName) {
		this.cabinetName = cabinetName;
	}

	public Integer getUpgradeStatus() {
		return upgradeStatus;
	}

	public void setUpgradeStatus(Integer upgradeStatus) {
		this.upgradeStatus = upgradeStatus;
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

	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

	public Integer getSuccessDoor() {
		return successDoor;
	}

	public void setSuccessDoor(Integer successDoor) {
		this.successDoor = successDoor;
	}

	public Integer getFailDoor() {
		return failDoor;
	}

	public void setFailDoor(Integer failDoor) {
		this.failDoor = failDoor;
	}

	public String getProvince() {
		return province;
	}

	public void setProvince(String province) {
		this.province = province;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}
}
