package com.gizwits.lease.device.cabinet2.ota.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;

import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author zsy
 * @since 2020-05-08
 */
@TableName("ota_rule_upgrade_record")
public class OtaRuleUpgradeRecord extends Model<OtaRuleUpgradeRecord> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 升级规则编号
     */
	@TableField("rule_sno")
	private String ruleSno;
	/**
	 * ota升级包id
	 */
	@TableField("ota_package_id")
	private Integer otaPackageId;
    /**
     * 柜子mac
     */
	@TableField("cabinet_mac")
	private String cabinetMac;
    /**
     * 柜子sno
     */
	@TableField("cabinet_sno")
	private String cabinetSno;
    /**
     * 站点名
     */
	@TableField("cabinet_name")
	private String cabinetName;
    /**
     * 升级状态 0 未升级；1 升级失败；2 升级成功
     */
	@TableField("upgrade_status")
	private Integer upgradeStatus;
    /**
     * 创建时间
     */
	@JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
	private Date ctime;
    /**
     * 更新时间
     */
	@JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
	private Date utime;

	/** 升级包版本号 */
	private Integer version;

	/** 成功仓门数 */
	@TableField("success_door")
	private Integer successDoor;

	/** 失败仓门数 */
	@TableField("fail_door")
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

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

	public Integer getOtaPackageId() {
		return otaPackageId;
	}

	public void setOtaPackageId(Integer otaPackageId) {
		this.otaPackageId = otaPackageId;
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
