package com.gizwits.lease.station.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.hibernate.validator.constraints.NotEmpty;

import java.util.Date;

/**
 * <p>
 * 站长用户
 * </p>
 *
 * @author zsy
 * @since 2019-05-24
 */
public class InvitationDetailQueryDto {


	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date beginTime;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date endTime;

	// 查询邀请详情
	/**邀请人id*/
	@NotEmpty(message ="邀请人信息不能为空!")
	private Integer inviterId;

	/** 被邀请人id */
	private Integer userId;

	/** 查询类型 1 已邀请 2 已缴费 3 已返券 4 已失效 */
	@NotEmpty(message ="查询类型不能为空!")
	private Integer type;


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

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public Integer getInviterId() {
		return inviterId;
	}

	public void setInviterId(Integer inviterId) {
		this.inviterId = inviterId;
	}
}
