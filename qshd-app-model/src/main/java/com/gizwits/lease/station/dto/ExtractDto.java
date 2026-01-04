package com.gizwits.lease.station.dto;

import com.baomidou.mybatisplus.annotations.TableField;

import java.math.BigDecimal;

/**
 * <p>
 * 站长用户
 * </p>
 *
 * @author zsy
 * @since 2019-06-04
 */
public class ExtractDto {

    /**
     * 开户行
     */
	private String openingBank;

	/**
	 * 银行卡号
	 */
	private String bankCardNumber;

	/**
	 * 税前提现金额
	 */
	private BigDecimal preTaxMoney;

	/**
	 * 税后提现金额
	 */
	private BigDecimal afterTaxMoney;

	/**
	 * 提现的审核状态
	 */
	private Integer status;

	/**
	 * 活动id
	 */
	private Integer activityId;

	/** 决绝原因 */
	private String refuseReason;

	public String getOpeningBank() {
		return openingBank;
	}

	public void setOpeningBank(String openingBank) {
		this.openingBank = openingBank;
	}

	public String getBankCardNumber() {
		return bankCardNumber;
	}

	public void setBankCardNumber(String bankCardNumber) {
		this.bankCardNumber = bankCardNumber;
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

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public String getRefuseReason() {
		return refuseReason;
	}

	public void setRefuseReason(String refuseReason) {
		this.refuseReason = refuseReason;
	}
}
