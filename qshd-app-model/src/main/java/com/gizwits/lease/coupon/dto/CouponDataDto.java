package com.gizwits.lease.coupon.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 优惠券-用户领取使用情况
 * </p>
 *
 * @author fuzball
 * @since 2018-08-09
 */

public class CouponDataDto implements Serializable{

    /**
     * id   id加密后的字符串
     */
    private Integer id;
    /**
     * 优惠券SN兑换码
     */
	private String couponKey;

    /**
     * 有效期
     */
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	private Date validTime;
    /**
     * 创建时间
     */
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	private Date ctime;
    /**
     * 用户id
     */
	private Integer userId;
    /**
	 * 优惠券类型 1:兑换月卡 2:满减
     */
	private Integer type;
    /**
     * 使用状态： 1：已领取  2:已使用 7 失效
     */
	private Integer used;

    /**
     * 适用城市
     */
	private String city;
    /**
     * 省份
     */
	private String province;

	/**
	 * 数量
	 */
	private Integer num;

	/**
	 * 金额
	 */
	private Double free;

	/**
	 * 单位
	 */
	private String unit;

	/** 满减的额度  满的金额  */
	private Double freeFlag;

	/** -1 表示永久有效  默认0*/
	private Integer permanentValidity;
	/**
	 * 能否退款，默认为1 true 可退款，不可退款标识为 0 false
	 */
	private Boolean isrefund;

	/** 是否可赠送 0 可赠送；1 不可赠送 */
	private Integer giveType;

	/** 产品类型  0 单电；1 双电*/
	private Integer productType;

	/** 领取用户的手机号码 */
	private String mobile;

	/** 是否领取  0 未领取； 1 已领取 */
	private Integer isReceive;

	/** 适用用户类型  0 全部用户；1 新用户；2 活跃用户；3  非活跃用户；4 回流用户 */
	private Integer userType;

	/** 加密id */
	private String encryId;

	/** 是否可用 0=可用， 1=不可用 */
	private Integer usable;

	public Boolean getIsrefund() {
		return isrefund;
	}

	public void setIsrefund(Boolean isrefund) {
		this.isrefund = isrefund;
	}



	public String getUnit() {
		return unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}

	public String getCouponKey() {
		return couponKey;
	}

	public void setCouponKey(String couponKey) {
		this.couponKey = couponKey;
	}


	public Date getValidTime() {
		return validTime;
	}

	public void setValidTime(Date validTime) {
		this.validTime = validTime;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public Integer getUsed() {
		return used;
	}

	public void setUsed(Integer used) {
		this.used = used;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getProvince() {
		return province;
	}

	public void setProvince(String province) {
		this.province = province;
	}

	public Integer getNum() {
		return num;
	}

	public void setNum(Integer num) {
		this.num = num;
	}

	public Double getFree() {
		return free;
	}

	public void setFree(Double free) {
		this.free = free;
	}

	public Double getFreeFlag() {
		return freeFlag;
	}

	public void setFreeFlag(Double freeFlag) {
		this.freeFlag = freeFlag;
	}

	public Integer getPermanentValidity() {
		return permanentValidity;
	}

	public void setPermanentValidity(Integer permanentValidity) {
		this.permanentValidity = permanentValidity;
	}

	public Integer getGiveType() {
		return giveType;
	}

	public void setGiveType(Integer giveType) {
		this.giveType = giveType;
	}

	public Integer getProductType() {
		return productType;
	}

	public void setProductType(Integer productType) {
		this.productType = productType;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public Integer getIsReceive() {
		return isReceive;
	}

	public void setIsReceive(Integer isReceive) {
		this.isReceive = isReceive;
	}

	public Integer getUserType() {
		return userType;
	}

	public void setUserType(Integer userType) {
		this.userType = userType;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getEncryId() {
		return encryId;
	}

	public void setEncryId(String encryId) {
		this.encryId = encryId;
	}

	public Integer getId() {
		return id;
	}

	public Integer getUsable() {
		return usable;
	}

	public void setUsable(Integer usable) {
		this.usable = usable;
	}
}
