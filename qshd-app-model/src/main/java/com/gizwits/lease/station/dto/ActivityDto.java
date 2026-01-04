package com.gizwits.lease.station.dto;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author zsy
 * @since 2019-05-27
 */
public class ActivityDto {

	public static final Integer AGREE = 1;   // 同意
	public static final Integer REFUSE = 2;  // 拒绝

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
	private Date startTime;
    /**
     * 结束时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date endTime;
    /**
     * 单人返利
     */
	private BigDecimal singlePersonRebate;

	//操作类型 1 同意 2 拒绝
	private Integer type;

	/**
	 * 活动id
	 */
	private Integer id;

	/**
	 * 邀请满x人后的单人返利金额
	 */
	private BigDecimal fullPersonRebate;

	/** 满的人数，对应 fullPersonRebate 字段 x 的值 */
	private Integer fullNumber;

	/** 1 单次返利  2 多次返利 */
	private Integer rebateType;

	/** 返利次数(多次返利) */
	private Integer rebateNumber;

	/** 多次返利金额，格式：“第一次金额”，“第二次金额”，“第三次金额” */
	private String rebateMoney;

	/** 是否是定制活动：  0 非定制 1 定制 */
	private Integer customized;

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

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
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

	public Integer getCustomized() {
		return customized;
	}

	public void setCustomized(Integer customized) {
		this.customized = customized;
	}
}
