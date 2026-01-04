package com.gizwits.lease.refund.entity;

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
 * 电池丢失找回退款审核
 * </p>
 *
 * @author fuzball
 * @since 2019-08-06
 */
@TableName("refund_loss_apply")
public class RefundLossApply extends Model<RefundLossApply> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 退款单id
     */
	@TableField("refund_no")
	private String refundNo;
    /**
     * 电池条码
     */
	@TableField("bar_code")
	private String barCode;
    /**
     * 状态：1待审核，2审核通过，3审核不通过，4已退款
     */
	private Integer status;
    /**
     * 对应的丢失记录表ID
     */
	@TableField("loss_record_id")
	private Integer lossRecordId;
    /**
     * 退款金额，押金或者保证金
     */
	private BigDecimal amount;
    /**
     * 应退回押金或者保证金，计算为 退款金额-逾期金额=此字段数值，不可更改
     */
	@TableField("refundable_amount")
	private BigDecimal refundableAmount;
    /**
     * 退回企业余额，则不生成券。
     */
	@TableField("company_fee")
	private BigDecimal companyFee;
    /**
     * 最终退回金额
     */
	@TableField("final_refund_fee")
	private BigDecimal finalRefundFee;
    /**
     * 应扣除的逾期金额
     */
	@TableField("overdue_fee")
	private BigDecimal overdueFee;
    /**
     * 逾期的天数
     */
	@TableField("overdue_day")
	private Integer overdueDay;
	/**
	 * 退款月卡天数明细，分企业，优惠券，个人月租扣除的天数,存入的json格式
	 */
	@TableField("card_day_info")
	private String cardDayInfo;
    /**
     * 退款月卡天数，自动生成对应的券给用户，默认0则不生成
     */
	@TableField("card_day")
	private Integer cardDay;
    /**
     * 用户id
     */
	@TableField("user_id")
	private Integer userId;
    /**
     * 用户手机号
     */
	@TableField("user_mobile")
	private String userMobile;
    /**
     * 用户昵称
     */
	@TableField("user_nickname")
	private String userNickname;
    /**
     * 用户真实姓名
     */
	@TableField("user_real_name")
	private String userRealName;
    /**
     * 申请退款原因
     */
	@TableField("refund_reason")
	private String refundReason;
    /**
     * 审核原因
     */
	@TableField("audit_reason")
	private String auditReason;
    /**
     * 审核人id
     */
	@TableField("auditor_sys_id")
	private Integer auditorSysId;
    /**
     * 审核人账户
     */
	@TableField("auditor_sys_name")
	private String auditorSysName;
    /**
     * 审核时间
     */
	@TableField("audit_time")
	private Date auditTime;
    /**
     * 退款人id
     */
	@TableField("refunder_sys_id")
	private Integer refunderSysId;
    /**
     * 操作人账户
     */
	@TableField("refunder_sys_name")
	private String refunderSysName;
    /**
     * 退款时间
     */
	@TableField("refund_time")
	private Date refundTime;
    /**
     * 申请人id
     */
	@TableField("sys_user_id")
	private Integer sysUserId;
    /**
     * 申请人账户
     */
	@TableField("sys_user_name")
	private String sysUserName;
    /**
     * 创建时间
     */
	private Date ctime;
    /**
     * 更新时间
     */
	private Date utime;
    /**
     * 扣除的个人押金订单号
     */
	@TableField("deposit_order_nos")
	private String depositOrderNos;
    /**
     * 扣除的企业保证金流水号
     */
	@TableField("deposit_company_order_nos")
	private String depositCompanyOrderNos;
    /**
     * 扣除租金卡号的orderNo
     */
	@TableField("order_nos")
	private String orderNos;
    /**
     * 订单id
     */
	@TableField("order_no")
	private String orderNo;
    /**
     * 企业ID
     */
	@TableField("company_id")
	private Integer companyId;
    /**
     * 企业名称
     */
	@TableField("company_name")
	private String companyName;
    /**
     * 省份
     */
	private String province;
    /**
     * 城市
     */
	private String city;


	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getRefundNo() {
		return refundNo;
	}

	public void setRefundNo(String refundNo) {
		this.refundNo = refundNo;
	}

	public String getBarCode() {
		return barCode;
	}

	public void setBarCode(String barCode) {
		this.barCode = barCode;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Integer getLossRecordId() {
		return lossRecordId;
	}

	public void setLossRecordId(Integer lossRecordId) {
		this.lossRecordId = lossRecordId;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public BigDecimal getRefundableAmount() {
		return refundableAmount;
	}

	public void setRefundableAmount(BigDecimal refundableAmount) {
		this.refundableAmount = refundableAmount;
	}

	public BigDecimal getCompanyFee() {
		return companyFee;
	}

	public void setCompanyFee(BigDecimal companyFee) {
		this.companyFee = companyFee;
	}

	public BigDecimal getFinalRefundFee() {
		return finalRefundFee;
	}

	public void setFinalRefundFee(BigDecimal finalRefundFee) {
		this.finalRefundFee = finalRefundFee;
	}

	public BigDecimal getOverdueFee() {
		return overdueFee;
	}

	public void setOverdueFee(BigDecimal overdueFee) {
		this.overdueFee = overdueFee;
	}

	public Integer getOverdueDay() {
		return overdueDay;
	}

	public void setOverdueDay(Integer overdueDay) {
		this.overdueDay = overdueDay;
	}

	public Integer getCardDay() {
		return cardDay;
	}

	public void setCardDay(Integer cardDay) {
		this.cardDay = cardDay;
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

	public String getRefundReason() {
		return refundReason;
	}

	public void setRefundReason(String refundReason) {
		this.refundReason = refundReason;
	}

	public String getAuditReason() {
		return auditReason;
	}

	public void setAuditReason(String auditReason) {
		this.auditReason = auditReason;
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

	public Date getAuditTime() {
		return auditTime;
	}

	public void setAuditTime(Date auditTime) {
		this.auditTime = auditTime;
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

	public Date getRefundTime() {
		return refundTime;
	}

	public void setRefundTime(Date refundTime) {
		this.refundTime = refundTime;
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

	public String getDepositOrderNos() {
		return depositOrderNos;
	}

	public void setDepositOrderNos(String depositOrderNos) {
		this.depositOrderNos = depositOrderNos;
	}

	public String getDepositCompanyOrderNos() {
		return depositCompanyOrderNos;
	}

	public void setDepositCompanyOrderNos(String depositCompanyOrderNos) {
		this.depositCompanyOrderNos = depositCompanyOrderNos;
	}

	public String getOrderNos() {
		return orderNos;
	}

	public void setOrderNos(String orderNos) {
		this.orderNos = orderNos;
	}

	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public Integer getCompanyId() {
		return companyId;
	}

	public void setCompanyId(Integer companyId) {
		this.companyId = companyId;
	}

	public String getCompanyName() {
		return companyName;
	}

	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}

	public String getProvince() {
		return province;
	}

	public void setProvince(String province) {
		this.province = province;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

	public String getCardDayInfo() {
		return cardDayInfo;
	}

	public void setCardDayInfo(String cardDayInfo) {
		this.cardDayInfo = cardDayInfo;
	}
}
