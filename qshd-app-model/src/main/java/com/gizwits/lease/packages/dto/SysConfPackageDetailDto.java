package com.gizwits.lease.packages.dto;

import com.baomidou.mybatisplus.annotations.TableField;

import java.util.Date;

/**
 * <p>
 * 冻结月卡配置
 * </p>
 *
 * @author zsy
 * @since 2018-12-26
 */
public class SysConfPackageDetailDto {

    private static final long serialVersionUID = 1L;

	/**
	 * 冻结月卡开始时间
	 */
	@TableField("start_blocked_time")
	private Date startBlockedTime;

	/**
	 * 冻结月卡功能结束时间
	 */
	private Date thawTime;

	/**
	 * 市
	 */
	private  String city;

	/**
	 * 用户id
	 */
	private Integer userId;

	/**
	 * 用户昵称
	 */
	private String userName;

	/**
	 * 解冻方式
	 */
	private Integer thawtType;

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public Date getStartBlockedTime() {
		return startBlockedTime;
	}

	public void setStartBlockedTime(Date startBlockedTime) {
		this.startBlockedTime = startBlockedTime;
	}

	public Date getThawTime() {
		return thawTime;
	}

	public void setThawTime(Date thawTime) {
		this.thawTime = thawTime;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public Integer getThawtType() {
		return thawtType;
	}

	public void setThawtType(Integer thawtType) {
		this.thawtType = thawtType;
	}
}
