package com.gizwits.lease.sharebenefit.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author jw
 * @since 2020-03-17
 */
@TableName("share_benefit_inviter")
public class ShareBenefitInviter extends Model<ShareBenefitInviter> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 站长id
     */
	@TableField("station_user_id")
	private Integer stationUserId;
    /**
     * 被邀请人id
     */
	@TableField("invitee_id")
	private Integer inviteeId;
    /**
     * 邀请时间/创建时间
     */
	@TableField("invitation_time")
	private Date invitationTime;
    /**
     * 修改时间
     */
	private Date utime;
    /**
     * 关联活动id（站长拉新活动id）
     */
	@TableField("activity_id")
	private Integer activityId;
    /**
     * 0 未分润 1 已分润
     */
	private Integer status;
    /**
     * 是否继续分润：0继续分润 1不再继续分润
     */
	@TableField("is_share_benefit")
	private Integer isShareBenefit;
    /**
     * 分润次数
     */
	@TableField("share_benefit_times")
	private Integer shareBenefitTimes;
    /**
     * 备注
     */
	private String remark;
    /**
     * 是否删除：0未删除 1删除
     */
	@TableField("is_deleted")
	private Integer isDeleted;


	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getStationUserId() {
		return stationUserId;
	}

	public void setStationUserId(Integer stationUserId) {
		this.stationUserId = stationUserId;
	}

	public Integer getInviteeId() {
		return inviteeId;
	}

	public void setInviteeId(Integer inviteeId) {
		this.inviteeId = inviteeId;
	}

	public Date getInvitationTime() {
		return invitationTime;
	}

	public void setInvitationTime(Date invitationTime) {
		this.invitationTime = invitationTime;
	}

	public Date getUtime() {
		return utime;
	}

	public void setUtime(Date utime) {
		this.utime = utime;
	}

	public Integer getActivityId() {
		return activityId;
	}

	public void setActivityId(Integer activityId) {
		this.activityId = activityId;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Integer getIsShareBenefit() {
		return isShareBenefit;
	}

	public void setIsShareBenefit(Integer isShareBenefit) {
		this.isShareBenefit = isShareBenefit;
	}

	public Integer getShareBenefitTimes() {
		return shareBenefitTimes;
	}

	public void setShareBenefitTimes(Integer shareBenefitTimes) {
		this.shareBenefitTimes = shareBenefitTimes;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public Integer getIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Integer isDeleted) {
		this.isDeleted = isDeleted;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
