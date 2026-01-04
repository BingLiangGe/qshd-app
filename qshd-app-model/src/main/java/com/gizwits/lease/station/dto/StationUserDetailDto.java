package com.gizwits.lease.station.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 站长用户
 * </p>
 *
 * @author zsy
 * @since 2019-05-24
 */
public class StationUserDetailDto {


    /**
     * 用户姓名
     */
	private String name;
    /**
     * 申请时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date ctime;
    /**
     * 手机号
     */
	private String mobile;
    /**
     * 身份证号码
     */
	private String cardNo;
	/**
	 * 返利 = 提现 + 未提现
	 */
	private BigDecimal rebate;

	/** 审核时间 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date auditTime;

	/**
	 * 总邀请人数
	 */
	private Integer totalInvitation;

	/**
	 * 失效人数
	 */
	private Integer invalidNumber;

	/**
	 * 返利人数
	 */
	private Integer rebateNumber;


	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getCardNo() {
		return  cardNo;
	}

	public void setCardNo(String  cardNo) {
		this. cardNo =  cardNo;
	}

	public BigDecimal getRebate() {
		return rebate;
	}

	public void setRebate(BigDecimal rebate) {
		this.rebate = rebate;
	}

	public Date getAuditTime() {
		return auditTime;
	}

	public void setAuditTime(Date auditTime) {
		this.auditTime = auditTime;
	}

	public Integer getTotalInvitation() {
		return totalInvitation;
	}

	public void setTotalInvitation(Integer totalInvitation) {
		this.totalInvitation = totalInvitation;
	}

	public Integer getInvalidNumber() {
		return invalidNumber;
	}

	public void setInvalidNumber(Integer invalidNumber) {
		this.invalidNumber = invalidNumber;
	}

	public Integer getRebateNumber() {
		return rebateNumber;
	}

	public void setRebateNumber(Integer rebateNumber) {
		this.rebateNumber = rebateNumber;
	}
}
