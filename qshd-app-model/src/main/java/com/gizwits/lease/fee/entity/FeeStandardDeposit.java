package com.gizwits.lease.fee.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableName;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author jw
 * @since 2020-06-22
 */
@TableName("fee_standard_deposit")
public class FeeStandardDeposit extends Model<FeeStandardDeposit> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
	private Integer id;
	@TableField("fee_standard_id")
	private Integer feeStandardId;
    /**
     * 梯度押金金额
     */
	@TableField("deposit_fee")
	private BigDecimal depositFee;
    /**
     * 服务费   元/天
     */
	@TableField("service_fee")
	private BigDecimal serviceFee;
    /**
     * 天数
     */
	private Integer days;
    /**
     * 对应芝麻信用分
     */
	@TableField("start_score")
	private Integer startScore;
    /**
     * 对应芝麻信用分
     */
	@TableField("end_score")
	private Integer endScore;
    /**
     * 创建时间
     */
	private Date ctime;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getFeeStandardId() {
		return feeStandardId;
	}

	public void setFeeStandardId(Integer feeStandardId) {
		this.feeStandardId = feeStandardId;
	}

	public BigDecimal getDepositFee() {
		return depositFee;
	}

	public void setDepositFee(BigDecimal depositFee) {
		this.depositFee = depositFee;
	}

	public BigDecimal getServiceFee() {
		return serviceFee;
	}

	public void setServiceFee(BigDecimal serviceFee) {
		this.serviceFee = serviceFee;
	}

	public Integer getDays() {
		return days;
	}

	public void setDays(Integer days) {
		this.days = days;
	}

	public Integer getStartScore() {
		return startScore;
	}

	public void setStartScore(Integer startScore) {
		this.startScore = startScore;
	}

	public Integer getEndScore() {
		return endScore;
	}

	public void setEndScore(Integer endScore) {
		this.endScore = endScore;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
