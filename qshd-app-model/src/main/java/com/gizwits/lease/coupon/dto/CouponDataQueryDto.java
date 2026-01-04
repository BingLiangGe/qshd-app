package com.gizwits.lease.coupon.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 *  优惠券详情查询
 * </p>
 *
 * @author zsy
 * @since 2019-04-08
 */

public class CouponDataQueryDto implements Serializable{


	private Integer couponId;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date beginTime;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date endTime;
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

	public Integer getCouponId() {
        return couponId;
	}

	public void setCouponId(Integer couponId) {
        this.couponId = couponId;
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
