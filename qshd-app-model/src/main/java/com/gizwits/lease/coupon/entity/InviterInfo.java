package com.gizwits.lease.coupon.entity;

import com.baomidou.mybatisplus.enums.IdType;

import java.math.BigDecimal;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author zsy
 * @since 2019-04-03
 */
@TableName("inviter_info")
public class InviterInfo extends Model<InviterInfo> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 邀请人id
     */
	@TableField("inviter_id")
	private Integer inviterId;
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
     * 被邀请人购买的月卡号
     */
	@TableField("order_no")
	private String orderNo;
    /**
     * 被邀请人购买月卡的时间
     */
	@TableField("pay_time")
	private Date payTime;
    /**
     * 是否返卷 1 已返； 2 未返
     */
	@TableField("is_coupon")
	private Integer isCoupon;

	@TableField("utime")
	private Date utime;

	/**
	 *  0 有效 1 失效
	 */
	@TableField("status")
	private Integer status;

	/** 失效类型 1 大于3天未购买月卡 2 月卡退款 3 被他人邀请 4 该地区暂无活动*/
	@TableField("invalid_type")
	private Integer invalidType;

	/** 关联得活动id */
	@TableField("activity_id")
	private Integer activityId;

	/** 返利金额 */
	@TableField("return_amount")
	private BigDecimal returnAmount;

	/** 第几次返利（标识当前返利属于多次返利活动的第几次返利） */
	@TableField("rebate_number")
	private Integer rebateNumber;

	/** 老带新绑定的优惠券id */
	@TableField(value="coupon_id")
	private Integer couponId;


	/** 提现状态  0未提现  1 已提现  */
	@TableField(value="extract_status")
	private Integer extractStatus;

	/** 提现id */
	@TableField(value="extract_id")
	private Integer extractId;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getInviterId() {
		return inviterId;
	}

	public void setInviterId(Integer inviterId) {
		this.inviterId = inviterId;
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

	public void setInvitationTime(Date InvitationTime) {
		this.invitationTime = InvitationTime;
	}

	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public Date getPayTime() {
		return payTime;
	}

	public void setPayTime(Date payTime) {
		this.payTime = payTime;
	}

	public Integer getIsCoupon() {
		return isCoupon;
	}

	public void setIsCoupon(Integer isCoupon) {
		this.isCoupon = isCoupon;
	}

	public Date getUtime() {
		return utime;
	}

	public void setUtime(Date utime) {
		this.utime = utime;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Integer getInvalidType() {
		return invalidType;
	}

	public void setInvalidType(Integer invalidType) {
		this.invalidType = invalidType;
	}

	public Integer getActivityId() {
		return activityId;
	}

	public void setActivityId(Integer activityId) {
		this.activityId = activityId;
	}

	public BigDecimal getReturnAmount() {
		return returnAmount;
	}

	public void setReturnAmount(BigDecimal returnAmount) {
		this.returnAmount = returnAmount;
	}

	public Integer getRebateNumber() {
		return rebateNumber;
	}

	public void setRebateNumber(Integer rebateNumber) {
		this.rebateNumber = rebateNumber;
	}

	public Integer getCouponId() {
		return couponId;
	}

	public void setCouponId(Integer couponId) {
		this.couponId = couponId;
	}

	public Integer getExtractStatus() {
		return extractStatus;
	}

	public void setExtractStatus(Integer extractStatus) {
		this.extractStatus = extractStatus;
	}

	public Integer getExtractId() {
		return extractId;
	}

	public void setExtractId(Integer extractId) {
		this.extractId = extractId;
	}
}
