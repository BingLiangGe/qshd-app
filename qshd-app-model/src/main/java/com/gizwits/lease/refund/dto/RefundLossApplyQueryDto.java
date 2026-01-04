package com.gizwits.lease.refund.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.annotation.Query;
import com.gizwits.boot.base.Constants;

import java.util.Date;

/**
 * <p>
 * 电池丢失找回退款审核查询sql
 * </p>
 *
 * @author fuzball
 * @since 2019-07-18
 */
public class RefundLossApplyQueryDto {

    /**
     * 退款单id
     */
	@Query(field = "refund_no", operator = Query.Operator.like)
	private String refundNo;
    /**
     * 状态：1待审核，2审核通过，3审核不通过，4已退款
     */
	@Query(field = "status", operator = Query.Operator.eq)
	private Integer status;
    /**
     * 对应的丢失记录表ID
     */
	@Query(field = "loss_record_id", operator = Query.Operator.eq)
	private String lossRecordId;

    /**
     * 用户id
     */
	@Query(field = "user_id", operator = Query.Operator.eq)
	private Integer userId;
    /**
     * 用户手机号
     */
	@Query(field = "user_mobile", operator = Query.Operator.like)
	private String userMobile;
    /**
     * 用户昵称
     */
	@Query(field = "user_nickname", operator = Query.Operator.like)
	private String userNickname;
    /**
     * 用户真实姓名
     */
	@Query(field = "user_real_name", operator = Query.Operator.like)
	private String userRealName;
    /**
     * 审核人id
     */
	@Query(field = "auditor_sys_id", operator = Query.Operator.eq)
	private Integer auditorSysId;
    /**
     * 审核人账户
     */
	@Query(field = "auditor_sys_name", operator = Query.Operator.like)
	private String auditorSysName;
    /**
     * 审核时间
     */
	@JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN)
	@Query(field = "ctime", operator = Query.Operator.ge)
	private Date startTime;
	@JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN)
	@Query(field = "ctime", operator = Query.Operator.le)
	private Date endTime;
    /**
     * 退款人id
     */
	@Query(field = "refunder_sys_id", operator = Query.Operator.eq)
	private Integer refunderSysId;
    /**
     * 操作人账户
     */
	@Query(field = "refunder_sys_name", operator = Query.Operator.like)
	private String refunderSysName;

    /**
     * 申请人id
     */
	@Query(field = "sys_user_id", operator = Query.Operator.eq)
	private Integer sysUserId;
    /**
     * 申请人账户
     */
	@Query(field = "sys_user_name", operator = Query.Operator.like)
	private String sysUserName;
    /**
     * 订单id
     */
	@Query(field = "order_no", operator = Query.Operator.like)
	private String orderNo;

	public String getRefundNo() {
		return refundNo;
	}

	public void setRefundNo(String refundNo) {
		this.refundNo = refundNo;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public String getLossRecordId() {
		return lossRecordId;
	}

	public void setLossRecordId(String lossRecordId) {
		this.lossRecordId = lossRecordId;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public String getUserMobile() {
		return userMobile;
	}

	public void setUserMobile(String userMobile) {
		this.userMobile = userMobile;
	}

	public String getUserNickname() {
		return userNickname;
	}

	public void setUserNickname(String userNickname) {
		this.userNickname = userNickname;
	}

	public String getUserRealName() {
		return userRealName;
	}

	public void setUserRealName(String userRealName) {
		this.userRealName = userRealName;
	}

	public Integer getAuditorSysId() {
		return auditorSysId;
	}

	public void setAuditorSysId(Integer auditorSysId) {
		this.auditorSysId = auditorSysId;
	}

	public String getAuditorSysName() {
		return auditorSysName;
	}

	public void setAuditorSysName(String auditorSysName) {
		this.auditorSysName = auditorSysName;
	}

	public Integer getRefunderSysId() {
		return refunderSysId;
	}

	public void setRefunderSysId(Integer refunderSysId) {
		this.refunderSysId = refunderSysId;
	}

	public String getRefunderSysName() {
		return refunderSysName;
	}

	public void setRefunderSysName(String refunderSysName) {
		this.refunderSysName = refunderSysName;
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


	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public Date getStartTime() {
		return startTime;
	}

	public void setStartTime(Date startTime) {
		this.startTime = startTime;
	}

	public Date getEndTime() {
		return endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}
}
