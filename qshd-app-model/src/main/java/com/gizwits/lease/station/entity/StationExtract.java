package com.gizwits.lease.station.entity;

import java.math.BigDecimal;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author zsy
 * @since 2019-06-03
 */
@TableName("station_extract")
public class StationExtract extends Model<StationExtract> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;

	/**
	 * 站长id
	 */

	@TableField("station_id")
	private Integer stationId;

    /**
     * 姓名
     */
	@TableField("name")
	private String name;
    /**
     * 银行卡号
     */
	@TableField("bank_card_number")
	private String bankCardNumber;
    /**
     * 开户行
     */
	@TableField("opening_bank")
	private String openingBank;
    /**
     * 税前提现金额
     */
	@TableField("pre_tax_money")
	private BigDecimal preTaxMoney;

	/**
	 * 税后提现金额
	 */
	@TableField("after_tax_money")
	private BigDecimal afterTaxMoney;
    /**
     * 提现状态 1 待处理  2 已处理
     */
	@TableField("status")
	private Integer status;
    /**
     * 申请时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	@TableField("apply_time")
	private Date applyTime;
    /**
     * 操作时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	@TableField("operation_time")
	private Date operationTime;
    /**
     * 创建时间
     */
	@TableField("ctime")
	private Date ctime;
    /**
     * 修改时间
     */
	@TableField("utime")
	private Date utime;
	/**
	 * 修改时间
	 */
	@TableField("activity_id")
	private Integer activityId;
	/**
	 * 拒绝原因
	 */
	@TableField("refuse_reason")
	private String refuseReason;
	/**
	 * 返利次数
	 */
	@TableField("rebate_number")
	private Integer rebateNumber;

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

	public String getBankCardNumber() {
		return bankCardNumber;
	}

	public void setBankCardNumber(String bankCardNumber) {
		this.bankCardNumber = bankCardNumber;
	}

	public String getOpeningBank() {
		return openingBank;
	}

	public void setOpeningBank(String openingBank) {
		this.openingBank = openingBank;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Date getApplyTime() {
		return applyTime;
	}

	public void setApplyTime(Date applyTime) {
		this.applyTime = applyTime;
	}

	public Date getOperationTime() {
		return operationTime;
	}

	public void setOperationTime(Date operationTime) {
		this.operationTime = operationTime;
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

	public Integer getStationId() {
		return stationId;
	}

	public void setStationId(Integer stationId) {
		this.stationId = stationId;
	}

	public BigDecimal getPreTaxMoney() {
		return preTaxMoney;
	}

	public void setPreTaxMoney(BigDecimal preTaxMoney) {
		this.preTaxMoney = preTaxMoney;
	}

	public BigDecimal getAfterTaxMoney() {
		return afterTaxMoney;
	}

	public void setAfterTaxMoney(BigDecimal afterTaxMoney) {
		this.afterTaxMoney = afterTaxMoney;
	}

	public Integer getActivityId() {
		return activityId;
	}

	public void setActivityId(Integer activityId) {
		this.activityId = activityId;
	}

	public String getRefuseReason() {
		return refuseReason;
	}

	public void setRefuseReason(String refuseReason) {
		this.refuseReason = refuseReason;
	}

	public Integer getRebateNumber() {
		return rebateNumber;
	}

	public void setRebateNumber(Integer rebateNumber) {
		this.rebateNumber = rebateNumber;
	}
}
