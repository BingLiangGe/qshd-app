package com.gizwits.lease.station.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 站长用户
 * </p>
 *
 * @author zsy
 * @since 2019-05-24
 */
public class ActivityDetailDto {

	/**
	 * 站长id
	 */
	private Integer id;
    /**
     * 站长名称
     */
	private String name;

	/**
	 * 返利时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date rebateTime;

	/**
	 * 返利金额 （活动详情列表）
	 */
	private BigDecimal rebateMoney;

	/**
	 * 用户昵称
	 */
	private String nickname;

	/**
     * 用户id
	 */
	private Integer userId;

	/**
	 * 返利状态
	 */
//	private Integer isCoupon;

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

	public Date getRebateTime() {
		return rebateTime;
	}

	public void setRebateTime(Date rebateTime) {
		this.rebateTime = rebateTime;
	}

	public BigDecimal getRebateMoney() {
		return rebateMoney;
	}

	public void setRebateMoney(BigDecimal rebateMoney) {
		this.rebateMoney = rebateMoney;
	}

	public String getNickname() {
		return nickname;
	}

	public void setNickname(String nickname) {
		this.nickname = nickname;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

}
