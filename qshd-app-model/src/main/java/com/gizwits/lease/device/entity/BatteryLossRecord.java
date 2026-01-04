package com.gizwits.lease.device.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 电池丢失记录列表
 * </p>
 *
 * @author fuzball
 * @since 2019-07-17
 */
@TableName("battery_loss_record")
public class BatteryLossRecord extends Model<BatteryLossRecord> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键，自增
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 添加时间
     */
	private Date ctime;
    /**
     * 设备序列号
     */
	private String sno;
    /**
     * 归属系统用户id
     */
	@TableField("sys_user_id")
	private Integer sysUserId;
    /**
     * 扣除押金金额
     */
	private Double deposit;
    /**
     * 扣除的押金订单号
     */
	@TableField("deposit_order_nos")
	private String depositOrderNos;
	/**
	 * 扣除的押金订单号
	 */
	@TableField("deposit_company_order_nos")
	private String depositComapanyOrderNos;
    /**
     * 扣除租金卡号的orderNo
     */
	@TableField("order_nos")
	private String orderNos;
    /**
     * 租借人
     */
	@TableField("user_id")
	private Integer userId;
    /**
     * 订单id
     */
	@TableField("order_no")
	private String orderNo;
    /**
     * 扣除租金的月卡时间
     */
	@TableField("deduct_time")
	private String deductTime;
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
     * 是否扣除企业用户
     */
	@TableField("is_company")
	private Boolean isCompany;
    /**
     * 扣除月卡金额
     */
	private Double fee;
	/**
	 * 扣除月卡金额
	 */
	@TableField("company_fee")
	private Double companyFee;
    /**
     * 处理结果  0  丢失   1 已找回
     */
	private Integer status;
    /**
     * 丢失原因
     */
	@TableField("loss_remake")
	private String lossRemake;
    /**
     * 电池找回时间，申请审核时间
     */
	@TableField("retrieve_time")
	private Date retrieveTime;
    /**
     * 审批退回状态 状态：1待审核，2审核通过，3审核不通过，4已退款
     */
	@TableField("audit_status")
	private Integer auditStatus;
    /**
     * 审批时间
     */
	@TableField("audit_time")
	private Date auditTime;
    /**
     * 审批单号
     */
	@TableField("audit_refund_no")
	private String auditRefundNo;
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

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public String getSno() {
		return sno;
	}

	public void setSno(String sno) {
		this.sno = sno;
	}

	public Integer getSysUserId() {
		return sysUserId;
	}

	public void setSysUserId(Integer sysUserId) {
		this.sysUserId = sysUserId;
	}

	public Double getDeposit() {
		return deposit;
	}

	public void setDeposit(Double deposit) {
		this.deposit = deposit;
	}

	public String getDepositOrderNos() {
		return depositOrderNos;
	}

	public void setDepositOrderNos(String depositOrderNos) {
		this.depositOrderNos = depositOrderNos;
	}

	public String getOrderNos() {
		return orderNos;
	}

	public void setOrderNos(String orderNos) {
		this.orderNos = orderNos;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public String getDeductTime() {
		return deductTime;
	}

	public void setDeductTime(String deductTime) {
		this.deductTime = deductTime;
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

	public Double getFee() {
		return fee;
	}

	public void setFee(Double fee) {
		this.fee = fee;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public String getLossRemake() {
		return lossRemake;
	}

	public void setLossRemake(String lossRemake) {
		this.lossRemake = lossRemake;
	}

	public Date getRetrieveTime() {
		return retrieveTime;
	}

	public void setRetrieveTime(Date retrieveTime) {
		this.retrieveTime = retrieveTime;
	}

	public Integer getAuditStatus() {
		return auditStatus;
	}

	public void setAuditStatus(Integer auditStatus) {
		this.auditStatus = auditStatus;
	}

	public Date getAuditTime() {
		return auditTime;
	}

	public void setAuditTime(Date auditTime) {
		this.auditTime = auditTime;
	}

	public String getAuditRefundNo() {
		return auditRefundNo;
	}

	public void setAuditRefundNo(String auditRefundNo) {
		this.auditRefundNo = auditRefundNo;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

	public Double getCompanyFee() {
		return companyFee;
	}

	public void setCompanyFee(Double companyFee) {
		this.companyFee = companyFee;
	}

	public String getDepositComapanyOrderNos() {
		return depositComapanyOrderNos;
	}

	public void setDepositComapanyOrderNos(String depositComapanyOrderNos) {
		this.depositComapanyOrderNos = depositComapanyOrderNos;
	}

	public Boolean getCompany() {
		return isCompany;
	}

	public void setCompany(Boolean company) {
		isCompany = company;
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
}
