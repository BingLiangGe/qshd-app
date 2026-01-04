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
 * @since 2019-06-03
 */
public class StationExtractDto {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
	private Integer id;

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
    /**
     * 操作时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date operationTime;
	/**
	 * 拒绝原因
	 */
	private String refuseReason;
	/**
	 * 身份证号
	 */
	private String cardNo;

	/** 站长id */
	private Integer stationId;

	/** 开户省份 */
	private String province;

	/** 开户城市 */
	private String city;

	/** 支行名称 */
	private String subBranch;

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

	public Date getOperationTime() {
		return operationTime;
	}

	public void setOperationTime(Date operationTime) {
		this.operationTime = operationTime;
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

	public String getRefuseReason() {
		return refuseReason;
	}

	public void setRefuseReason(String refuseReason) {
		this.refuseReason = refuseReason;
	}

	public String getCardNo() {
		return cardNo;
	}

	public void setCardNo(String cardNo) {
		this.cardNo = cardNo;
	}

	public Integer getStationId() {
		return stationId;
	}

	public void setStationId(Integer stationId) {
		this.stationId = stationId;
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

	public String getSubBranch() {
		return subBranch;
	}

	public void setSubBranch(String subBranch) {
		this.subBranch = subBranch;
	}
}
