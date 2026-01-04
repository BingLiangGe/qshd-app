package com.gizwits.lease.notice.dto;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 公告实体
 * </p>
 *
 * @author zsy
 * @since 2019-01-28
 */
@TableName("notice")
public class NoticePageDto {

    private static final long serialVersionUID = 1L;

    private Integer id;

	/**
	 * 创建时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date ctime;

	/**
	 * 发布时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date releaseTime;

	/**
	 * 公告标题
	 */
	private  String title;

	/**
	 * 状态 3 待发布 1 发布中 2 已失效 4,"已过期" 5,"已下架"
	 */
	private  Integer stat;

	/**
	 * 系统管理账户名称
	 */
	private String username;

	/**
     * 结束时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date endTime;

	/** 公告详情 */
	private String noticeDetail;

	/**
	 * 0 显示在小程序首页 1不显示首页
	 */
	private Integer displayType;

	/** 过期类型  0 过期后在小程序展示，1 过期后不在小程序展示 */
	private Integer expiredType;

	public Integer getExpiredType() {
		return expiredType;
	}

	public void setExpiredType(Integer expiredType) {
		this.expiredType = expiredType;
	}

	public Integer getDisplayType() {
		return displayType;
	}

	public void setDisplayType(Integer displayType) {
		this.displayType = displayType;
	}

	public String getNoticeDetail() {
		return noticeDetail;
	}

	public void setNoticeDetail(String noticeDetail) {
		this.noticeDetail = noticeDetail;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public Date getReleaseTime() {
		return releaseTime;
	}

	public void setReleaseTime(Date releaseTime) {
		this.releaseTime = releaseTime;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public Integer getStat() {
		return stat;
	}

	public void setStat(Integer stat) {
		this.stat = stat;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public Date getEndTime() {
		return endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}

}
