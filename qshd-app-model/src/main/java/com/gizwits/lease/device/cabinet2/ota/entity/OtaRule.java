package com.gizwits.lease.device.cabinet2.ota.entity;

import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;

/**
 * <p>
 * 2.0 柜子ota 升级包升级规则记录表
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-03-19
 */
@TableName("ota_rule")
public class OtaRule extends Model<OtaRule> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 柜子软件版本
     */
	@TableField("ota_package_id")
	private Integer otaPackageId;

	private String sno;
    /**
     * 0待开始1进行中2结束
     */
	private Integer status;
    /**
     * 推送区域
     */
	private String city;
    /**
     * 柜子mac 地址
     */
	@TableField("cabinet_mac")
	private String cabinetMac;
    /**
     * 开始时间
     */
	@TableField("begin_time")
	private Date beginTime;
    /**
     * 结束时间
     */
	@TableField("end_time")
	private Date endTime;
    /**
     * 规则创建时间
     */
	private Date ctime;

	/**
	 * 规则更新时间
	 */
	private Date utime;
    /**
     * 0:未删除1：删除
     */
	@TableField("is_deleted")
	private Integer isDeleted;

	/**
	 *  0:代表区域,
	 * 1:代表按照柜子mac
	 */
	private Integer type;

	/** 是否强制升级 0  不强制(低升高) 1 强制（升级所有） */
	@TableField("force_type")
	private Integer forceType;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getOtaPackageId() {
		return otaPackageId;
	}

	public void setOtaPackageId(Integer otaPackageId) {
		this.otaPackageId = otaPackageId;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getCity() {
		return city;
	}

	public String getCabinetMac() {
		return cabinetMac;
	}

	public void setCabinetMac(String cabinetMac) {
		this.cabinetMac = cabinetMac;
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

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public void setIsDeleted(Integer isDeleted) {
		this.isDeleted = isDeleted;
	}

	public Integer getIsDeleted() {
		return isDeleted;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public Integer getType() {
		return type;
	}

	public void setUtime(Date utime) {
		this.utime = utime;
	}

	public Date getUtime() {
		return utime;
	}

	public void setSno(String sno) {
		this.sno = sno;
	}

	public String getSno() {
		return sno;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

	public Integer getForceType() {
		return forceType;
	}

	public void setForceType(Integer forceType) {
		this.forceType = forceType;
	}
}
