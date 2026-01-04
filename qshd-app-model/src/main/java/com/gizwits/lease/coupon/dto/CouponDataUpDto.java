package com.gizwits.lease.coupon.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 *
 * </p>
 *
 * @author zsy
 * @since 2019-04-08
 */

public class CouponDataUpDto implements Serializable{

	/** CouponData 的 id */
	private  Integer id;

	/** 发放时间 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date ctime;

	/** 使用时间 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date utime;
    /**
     * 用户id
     */
	private Integer userId;

	/** 用户昵称 */
	private String nickname;

    /**
     * 使用状态： 1：已领取  2:已使用 7 失效
     */
	private Integer used;

    /**
     * 适用城市
     */
	private String city;

	/** 发放原因 */
	private String remarks;

	/** 优惠券的key */
	private String couponKey;

	/** 有效时间 */
	private Date validTime;

	/** 永久有效标识 永久有效 1  */
	private Integer permanentValidity;

	/**
	 * 单位
	 */
	private String unit;
	/**
	 * 数量
	 */
	private Integer num;

	/**
	 * 金额
	 */
	private Double free;

	public String getUnit() {
		return unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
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

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public void setId(int id) {
        this.id = id;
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

	public Integer getPermanentValidity() {
		return permanentValidity;
	}

	public void setPermanentValidity(Integer permanentValidity) {
		this.permanentValidity = permanentValidity;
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

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public String getNickname() {
		return nickname;
	}

	public void setNickname(String nickname) {
		this.nickname = nickname;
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
}
