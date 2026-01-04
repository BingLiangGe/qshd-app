package com.gizwits.lease.packages.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 包时套餐订单
 * </p>
 *
 * @author Joke
 * @since 2018-05-16
 */
@TableName("time_package_blocked")
public class TimePackageBlocked extends Model<TimePackageBlocked> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id",type= IdType.AUTO)
	private Integer id;

	private Date ctime;

	private Date utime;

	/** 活动id */
	@TableField("activity_id")
	private Integer activityId;

	/** 用户id */
	@TableField("user_id")
	private Integer userId;

	/** 用户昵称 */
	@TableField("user_name")
	private String userName;

	/** 月卡号 */
	@TableField("order_no")
	private String orderNo;

	/**
	 * 月卡是否冻结 默认0 未冻结；  1 已冻结
	 */
	@TableField("is_blocked")
	private Integer isBlocked;

	/**
	 * 月卡冻结开始时间
	 */
	@TableField("start_blocked_time")
	private Date startBlockedTime;

	/**
	 * 解冻时间
	 */
	@TableField("thawt_time")
	private Date thawtTime;

	/**
	 * 月卡解冻类型 0 手动解冻 1 自动解冻 2 未解冻
	 */
	@TableField("thawt_type")
	private Integer thawtType;
	/**
	 * 省
	 */
	private String province;
	/**
	 * 市
	 */
	private String city;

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

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getActivityId() {
		return activityId;
	}

	public void setActivityId(Integer activityId) {
		this.activityId = activityId;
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

	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public Integer getIsBlocked() {
		return isBlocked;
	}

	public void setIsBlocked(Integer isBlocked) {
		this.isBlocked = isBlocked;
	}

	public Date getStartBlockedTime() {
		return startBlockedTime;
	}

	public void setStartBlockedTime(Date startBlockedTime) {
		this.startBlockedTime = startBlockedTime;
	}

	public Integer getThawtType() {
		return thawtType;
	}

	public void setThawtType(Integer thawtType) {
		this.thawtType = thawtType;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

	public Date getThawtTime() {
		return thawtTime;
	}

	public void setThawtTime(Date thawtTime) {
		this.thawtTime = thawtTime;
	}
}
