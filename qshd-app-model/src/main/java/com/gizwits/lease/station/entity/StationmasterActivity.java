package com.gizwits.lease.station.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.math.BigDecimal;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author zsy
 * @since 2019-05-27
 */
@TableName("stationmaster_activity")
public class StationmasterActivity extends Model<StationmasterActivity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 活动名称
     */
	private String name;
    /**
     * 活动地区
     */
	private String city;
    /**
     * 开始时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	@TableField("start_time")
	private Date startTime;
    /**
     * 结束时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	@TableField("end_time")
	private Date endTime;
    /**
     * 单人返利（单次返利）
     */
	@TableField("single_person_rebate")
	private BigDecimal singlePersonRebate;
    /**
     * 创建时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	@TableField("ctime")
	private Date ctime;
    /**
     * 修改时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	@TableField("utime")
	private Date utime;
    /**
     * 活动状态 1待审核  2 待上线 3 已上线 4 已结束 5 已拒绝
     */
	@TableField("status")
	private Integer status;

	/**
	 * 审核时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	@TableField("audit_time")
	private Date auditTime;

	/**
	 * 邀请满x人后，邀请人返现金额
	 */
	@TableField("full_person_rebate")
	private BigDecimal fullPersonRebate;

	/** 满的人数，对应 fullPersonRebate 字段 x 的值 */
	@TableField("full_number")
	private Integer fullNumber;

	/** 1 单次返利  2 多次返利 */
	@TableField("rebate_type")
	private Integer rebateType;

	/** 返利次数(多次返利) */
	@TableField("rebate_number")
	private Integer rebateNumber;

	/** 多次返利金额，格式：“第一次金额”，“第二次金额”，“第三次金额” */
	@TableField("rebate_money")
	private String rebateMoney;

	/** 返利状态 2 待开始 3 进行中 4 已结束 */
	@TableField("rebate_status")
	private Integer rebateStatus;

	/**  是否是定制活动：  0 非定制 1 定制  */
	private Integer customized;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public Date getStartTime() {
		return startTime;
	}

	public void setStartTime(Date startTime) {
		this.startTime = startTime;
	}

	public Date getEndTime() {
		return endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}

	public BigDecimal getSinglePersonRebate() {
		return singlePersonRebate;
	}

	public void setSinglePersonRebate(BigDecimal singlePersonRebate) {
		this.singlePersonRebate = singlePersonRebate;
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

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

	public Date getAuditTime() {
		return auditTime;
	}

	public void setAuditTime(Date auditTime) {
		this.auditTime = auditTime;
	}

	public BigDecimal getFullPersonRebate() {
		return fullPersonRebate;
	}

	public void setFullPersonRebate(BigDecimal fullPersonRebate) {
		this.fullPersonRebate = fullPersonRebate;
	}

	public Integer getFullNumber() {
		return fullNumber;
	}

	public void setFullNumber(Integer fullNumber) {
		this.fullNumber = fullNumber;
	}

	public Integer getRebateType() {
		return rebateType;
	}

	public void setRebateType(Integer rebateType) {
		this.rebateType = rebateType;
	}

	public Integer getRebateNumber() {
		return rebateNumber;
	}

	public void setRebateNumber(Integer rebateNumber) {
		this.rebateNumber = rebateNumber;
	}

	public String getRebateMoney() {
		return rebateMoney;
	}

	public void setRebateMoney(String rebateMoney) {
		this.rebateMoney = rebateMoney;
	}

	public Integer getRebateStatus() {
		return rebateStatus;
	}

	public void setRebateStatus(Integer rebateStatus) {
		this.rebateStatus = rebateStatus;
	}

	public Integer getCustomized() {
		return customized;
	}

	public void setCustomized(Integer customized) {
		this.customized = customized;
	}
}
