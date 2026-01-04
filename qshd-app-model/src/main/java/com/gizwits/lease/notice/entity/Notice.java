package com.gizwits.lease.notice.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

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
public class Notice extends Model<Notice> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
	/**
	 * 创建时间
	 */
	@TableField("ctime")
	private Date ctime;

	/**
	 * 修改时间
	 */
	@TableField("utime")
	private Date utime;

	/**
	 * 发布时间
	 */
	@TableField("release_time")
	private Date releaseTime;

	/**
	 * 公告标题
	 */
	@TableField("title")
	private  String title;

	/**
	 * 公告详情
	 */
	@TableField("notice_detail")
	private  String noticeDetail;

	/**
	 * 状态 3 待发布 1 发布中 2 已失效 4,"已过期" 5,"已下架"
	 */
	@TableField("stat")
	private  Integer stat;


	/**
	 * 系统管理账户id
	 */
	@TableField("sys_user_id")
	private Integer sysUserId;

	/**
	 * 系统管理账户名称
	 */
	@TableField("username")
	private String username;

	/**
	 * 结束时间
	 */
	@TableField("end_time")
	private Date endTime;

	/**
	 * 过期类型  0 过期后在小程序展示，1 过期后不在小程序展示
	 */
	@TableField("expired_type")
	private Integer expiredType;

	/**
	 * 0 显示在小程序首页 1不显示首页
	 */
	@TableField("display_type")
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

	public Date getUtime() {
		return utime;
	}

	public void setUtime(Date utime) {
		this.utime = utime;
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

	public String getNoticeDetail() {
		return noticeDetail;
	}

	public void setNoticeDetail(String noticeDetail) {
		this.noticeDetail = noticeDetail;
	}

	public Integer getStat() {
		return stat;
	}

	public void setStat(Integer stat) {
		this.stat = stat;
	}

	public Integer getSysUserId() {
		return sysUserId;
	}

	public void setSysUserId(Integer sysUserId) {
		this.sysUserId = sysUserId;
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

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
