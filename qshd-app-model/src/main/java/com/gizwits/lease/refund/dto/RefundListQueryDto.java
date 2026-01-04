package com.gizwits.lease.refund.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gizwits.boot.annotation.Query;
import com.gizwits.boot.base.Constants;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 退款申请表
 * </p>
 *
 * @author Joke
 * @since 2018-02-08
 */
public class RefundListQueryDto {
	@Query(field = "status", operator = Query.Operator.eq)
	private Integer status;
	@Query(field = "order_no", operator = Query.Operator.like)
	private String orderNo;
	@Query(field = "user_mobile", operator = Query.Operator.like)
	private String userMobile;
	@JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN)
	@Query(field = "ctime", operator = Query.Operator.ge)
	private Date startTime;
	@JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN)
	@Query(field = "ctime", operator = Query.Operator.le)
	private Date endTime;
	@JsonIgnore
	@Query(field = "sys_user_id", operator = Query.Operator.in)
	private List<Integer> sysUserIds;
	@JsonIgnore
	private List<String> refundNos;

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public String getUserMobile() {
		return userMobile;
	}

	public void setUserMobile(String userMobile) {
		this.userMobile = userMobile;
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

	public List<Integer> getSysUserIds() {
		return sysUserIds;
	}

	public void setSysUserIds(List<Integer> sysUserIds) {
		this.sysUserIds = sysUserIds;
	}

	public List<String> getRefundNos() {
		return refundNos;
	}

	public void setRefundNos(List<String> refundNos) {
		this.refundNos = refundNos;
	}
}
