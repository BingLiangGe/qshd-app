package com.gizwits.lease.activity.dto;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zsy
 * @since 2019-11-04
 */
public class ActivityLotteryRecordDto {

    /**
     * 抽奖id,抽奖编号
     */
	private Integer id;
    /**
     * 获得奖品
     */
	private String winPrizes;
    /**
     * 抽奖时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date lckyDrawTime;

    /**
     * 物流编号
     */
	private String logisticsNumber;

	/**
	 * 发货状态   未发货  已发货
	 */
	private Object grantStatus;

	/**
	 * 收件人
	 */
	private String addressee;
	/**
	 * 电话号码
	 */
	private String mobile;
	/**
	 * 省
	 */
	private String province;
	/**
	 * 市
	 */
	private String city;
	/**
	 * 详细地址
	 */
	private String address;

	private String receiptDetails;

	private Integer userId;

	/** 用户名/昵称 */
	private String nickName;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getWinPrizes() {
		return winPrizes;
	}

	public void setWinPrizes(String winPrizes) {
		this.winPrizes = winPrizes;
	}

	public Date getLckyDrawTime() {
		return lckyDrawTime;
	}

	public void setLckyDrawTime(Date lckyDrawTime) {
		this.lckyDrawTime = lckyDrawTime;
	}

	public String getLogisticsNumber() {
		return logisticsNumber;
	}

	public void setLogisticsNumber(String logisticsNumber) {
		this.logisticsNumber = logisticsNumber;
	}

	public Object getGrantStatus() {
		return grantStatus;
	}

	public void setGrantStatus(Object grantStatus) {
		this.grantStatus = grantStatus;
	}

	public String getAddressee() {
		return addressee;
	}

	public void setAddressee(String addressee) {
		this.addressee = addressee;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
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

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getReceiptDetails() {
		return receiptDetails;
	}

	public void setReceiptDetails(String receiptDetails) {
		this.receiptDetails = receiptDetails;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public String getNickName() {
		return nickName;
	}

	public void setNickName(String nickName) {
		this.nickName = nickName;
	}
}
