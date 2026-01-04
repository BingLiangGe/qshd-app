package com.gizwits.lease.notice.dto;

import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * <p>
 *
 * </p>
 *
 * @author zsy
 * @since 2019-01-28
 */
@TableName("notice")
public class NoticeAddDto {

    private static final long serialVersionUID = 1L;

	/**
	 * 发布时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
//	@TableField("release_time")
	private Date releaseTime;

	/**
	 * 公告标题
	 */
//	@TableField("title")
	private  String title;

	/**
     * 结束时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
//	@TableField("end_time")
	private Date endTime;

	/**
	 * 公告详情
	 */
//	@TableField("notice_detail")
	private  String noticeDetail;

	/**
	 * 过期类型  0 过期后在小程序展示，1 过期后不在小程序展示
	 */
//	@TableField("expired_type")
	private Integer expiredType;

	/**
	 * 0 显示在小程序首页 1不显示首页
	 */
	private Integer displayType;

	public Integer getDisplayType() {
		return displayType;
	}

	public void setDisplayType(Integer displayType) {
		this.displayType = displayType;
	}

	public Integer getExpiredType() {
		return expiredType;
	}

	public void setExpiredType(Integer expiredType) {
		this.expiredType = expiredType;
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

	public Date getEndTime() {
		return endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}

	public String getNoticeDetail() {
		return noticeDetail;
	}

	public void setNoticeDetail(String noticeDetail) {
		this.noticeDetail = noticeDetail;
	}
}
