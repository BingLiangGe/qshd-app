package com.gizwits.lease.activity.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;

import java.io.Serializable;
import java.util.Date;

/**
 * @author jw
 * @since 2020-01-13
 */
@TableName("activity")
public class Activity extends Model<Activity> {

    private static final long serialVersionUID = 1L;

    /**
     * 活动id
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;

	/**
	 * 标题
	 */
	private String title;

	/**
	 * 活动图片
	 */
	private String picture;

	/**
	 * 跳转链接
	 */
	private String url;

	/**
	 * 活动状态  1：预告中 2：进行中 3：已结束
	 */
	private Integer status;

	/**
	 * 活动开始时间
	 */
	@TableField("begin_time")
	@JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
	private Date beginTime;

	/**
	 * 活动结束时间
	 */
	@TableField("end_time")
	@JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
	private Date endTime;

	/**
	 * 创建时间
	 */
	@JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
	private Date ctime;

	/**
	 * 更新时间
	 */
	@JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
	private Date utime;

    /**
     * 创建人id
     */
	@TableField("sys_user_id")
	private Integer sysUserId;

	/**
	 * 创建人名称
	 */
	@TableField("sys_user_name")
	private String sysUserName;

    /**
     * 是否删除：0未删除 1已删除
     */
	@TableField("is_deleted")
	private Integer isDeleted;

	@Override
	protected Serializable pkVal() {
		return null;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getPicture() {
		return picture;
	}

	public void setPicture(String picture) {
		this.picture = picture;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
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

	public Integer getSysUserId() {
		return sysUserId;
	}

	public void setSysUserId(Integer sysUserId) {
		this.sysUserId = sysUserId;
	}

	public String getSysUserName() {
		return sysUserName;
	}

	public void setSysUserName(String sysUserName) {
		this.sysUserName = sysUserName;
	}

	public Integer getIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Integer isDeleted) {
		this.isDeleted = isDeleted;
	}

	@Override
	public String toString() {
		return "Activity{" +
				"id=" + id +
				", title='" + title + '\'' +
				", picture='" + picture + '\'' +
				", url='" + url + '\'' +
				", status=" + status +
				", beginTime=" + beginTime +
				", endTime=" + endTime +
				", ctime=" + ctime +
				", utime=" + utime +
				", sysUserId=" + sysUserId +
				", sysUserName='" + sysUserName + '\'' +
				", isDeleted=" + isDeleted +
				'}';
	}
}
