package com.gizwits.lease.station.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author zsy
 * @since 2019-12-21
 */
public class StationmasterExtractDto {

    private static final long serialVersionUID = 1L;

    /**
     * 姓名
     */
	private String name;
    /**
     * 银行卡号
     */
	private String bankCardNumber;
    /**
     * 开户行
     */
	private String openingBank;
    /**
     * 税前提现金额
     */
	private BigDecimal preTaxMoney;

	/**
	 * 税后提现金额
	 */
	private BigDecimal afterTaxMoney;
    /**
     * 提现状态 1 待处理  2 已处理
     */
	private String status;
    /**
     * 申请时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date applyTime;

	/** 活动名称 */
	private String activityName;

	/** 对应活动提现次数 */
	private Integer rebateNumber;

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

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Date getApplyTime() {
		return applyTime;
	}

	public void setApplyTime(Date applyTime) {
		this.applyTime = applyTime;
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

	public String getActivityName() {
		return activityName;
	}

	public void setActivityName(String activityName) {
		this.activityName = activityName;
	}

	public Integer getRebateNumber() {
		return rebateNumber;
	}

	public void setRebateNumber(Integer rebateNumber) {
		this.rebateNumber = rebateNumber;
	}
}
