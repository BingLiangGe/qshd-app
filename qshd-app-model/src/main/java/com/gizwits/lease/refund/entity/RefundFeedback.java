package com.gizwits.lease.refund.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 退款原因反馈
 * </p>
 *
 * @author fuzball
 * @since 2018-09-04
 */
@TableName("refund_feedback")
public class RefundFeedback extends Model<RefundFeedback> {

    private static final long serialVersionUID = 1L;

    /**
     * 自增ID
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 用户ID
     */
	@TableField("user_id")
	private Integer userId;
	private Date ctime;
    /**
     * 问题反馈编号
     */
	@TableField("reason_id")
	private String reasonId;
    /**
     * 文字反馈
     */
	@TableField("reason_context")
	private String reasonContext;
    /**
     * 最近缴纳押金时间
     */
	@TableField("pay_time")
	private Date payTime;

	/**
	 * 充值单号
	 */
	@TableField("charge_order_no")
	private String chargeOrderNo;


	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public String getReasonId() {
		return reasonId;
	}

	public void setReasonId(String reasonId) {
		this.reasonId = reasonId;
	}

	public String getReasonContext() {
		return reasonContext;
	}

	public void setReasonContext(String reasonContext) {
		this.reasonContext = reasonContext;
	}

	public Date getPayTime() {
		return payTime;
	}

	public void setPayTime(Date payTime) {
		this.payTime = payTime;
	}

	public String getChargeOrderNo() {
		return chargeOrderNo;
	}

	public void setChargeOrderNo(String chargeOrderNo) {
		this.chargeOrderNo = chargeOrderNo;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
