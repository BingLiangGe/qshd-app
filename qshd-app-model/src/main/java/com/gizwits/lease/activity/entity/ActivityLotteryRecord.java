package com.gizwits.lease.activity.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;

import java.io.Serializable;

/**
 * <p>
 * 抽奖记录
 * </p>
 *
 * @author zsy
 * @since 2019-11-04
 */
@TableName("activity_lottery_record")
public class ActivityLotteryRecord extends Model<ActivityLotteryRecord> {

    private static final long serialVersionUID = 1L;

    /**
     * 抽奖id
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 用户id
     */
	@TableField("user_id")
	private Integer userId;
    /**
     * 创建时间
     */
	@JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
	private Date ctime;
    /**
     * 修改时间
     */
	@JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
	private Date utime;
    /**
     * 获得奖品
     */
	@TableField("win_prizes")
	private String winPrizes;
    /**
     * 抽奖时间
     */
	@TableField("lcky_draw_time")
	@JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
	private Date lckyDrawTime;
    /**
     * 是否删除：0未删除 1已删除
     */
	@TableField("is_deleted")
	private Integer isDeleted;

	/**
	 * 发货状态  0 未发货 1 已发货
	 */
	@TableField("grant_status")
	private Integer grantStatus;

	/**
	 * 物流编号
	 */
	@TableField("logistics_number")
	private String logisticsNumber;

	/**
	 * 奖品类型
	 */
	private Integer lv;

	/**
	 * 用户名
	 */
	@TableField("user_name")
	private String userName;


	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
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

	public Integer getIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Integer isDeleted) {
		this.isDeleted = isDeleted;
	}

	public Integer getLv() {
		return lv;
	}

	public void setLv(Integer lv) {
		this.lv = lv;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

	public Integer getGrantStatus() {
		return grantStatus;
	}

	public void setGrantStatus(Integer grantStatus) {
		this.grantStatus = grantStatus;
	}

	public String getLogisticsNumber() {
		return logisticsNumber;
	}

	public void setLogisticsNumber(String logisticsNumber) {
		this.logisticsNumber = logisticsNumber;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}
}
