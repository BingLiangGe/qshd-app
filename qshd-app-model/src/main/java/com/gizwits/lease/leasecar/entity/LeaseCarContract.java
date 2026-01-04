package com.gizwits.lease.leasecar.entity;

import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 车电租赁合约表
 *
 * @author Bruce
 * @email tiancaiboshuai@163.com
 * @date 2020-08-10 10:38:37
 */
@TableName("lease_car_contract")
public class LeaseCarContract implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 租约编号
	 */
	@TableId("contract_no")
	private String contractNo;

	/**
	 * 用户ID
	 */
	@TableField("user_id")
	private Integer userId;

	/**
	 * 所属商家ID
	 */
	@TableField("shop_id")
	private Integer shopId;

	/**
	 * 站点ID
	 */
	@TableField("site_id")
	private Integer siteId;

	/**
	 * 车辆型号ID
	 */
	@TableField("car_id")
	private Integer carId;

	/**
	 * 绑定的车架号
	 */
	@TableField("car_no")
	private String carNo;

	/**
	 * 车牌
	 */
	@TableField("car_license")
	private String carLicense;

	/**
	 * 租约附件图片、多个以“,”隔开（如租车人身份证照片、真人照片）
	 */
	@TableField("contract_files")
	private String contractFiles;

	/**
	 * 租约开始时间
	 */
	@TableField("start_date")
	private String startDate;

	/**
	 * 租约结束时间
	 */
	@TableField("end_date")
	private String endDate;

	/**
	 * 租约月数
	 */
	@TableField("lease_num")
	private Integer leaseNum;

	/**
	 * 租约天数
	 */
	@TableField("days")
	private Integer days;

	/**
	 * 逾期天数
	 */
	@TableField("overdue_days")
	private Integer overdueDays;

	/**
	 * 逾期金额（逾期单价 * 逾期天数）
	 */
	@TableField("overdue_amount")
	private BigDecimal overdueAmount;

	/** 最近一笔订单号 */
	@TableField("last_order_no")
	private String lastOrderNo;

	/**
	 * 创建时间
	 */
	@TableField("ctime")
	private Date ctime;

	/**
	 * 更新时间
	 */
	@TableField("utime")
	private Date utime;

	/**
	 * 状态（0:待绑定车辆、 1:服务中、 2：租约结束、3、已退款）默认0
	 */
	@TableField("status")
	private Integer status;

	/**
	 * 备注
	 */
	@TableField("remarks")
	private String remarks;

	/**
	 * 是否删除：0未删除 1已删除、默认0
	 */
	@TableField("is_deleted")
	private Integer isDeleted;


	public String getLastOrderNo() {
		return lastOrderNo;
	}

	public void setLastOrderNo(String lastOrderNo) {
		this.lastOrderNo = lastOrderNo;
	}

	public String getContractNo() {
		return contractNo;
	}

	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public Integer getShopId() {
		return shopId;
	}

	public void setShopId(Integer shopId) {
		this.shopId = shopId;
	}

	public Integer getSiteId() {
		return siteId;
	}

	public void setSiteId(Integer siteId) {
		this.siteId = siteId;
	}

	public Integer getCarId() {
		return carId;
	}

	public void setCarId(Integer carId) {
		this.carId = carId;
	}

	public String getCarNo() {
		return carNo;
	}

	public void setCarNo(String carNo) {
		this.carNo = carNo;
	}

	public String getCarLicense() {
		return carLicense;
	}

	public void setCarLicense(String carLicense) {
		this.carLicense = carLicense;
	}

	public String getContractFiles() {
		return contractFiles;
	}

	public void setContractFiles(String contractFiles) {
		this.contractFiles = contractFiles;
	}

	public String getStartDate() {
		return startDate;
	}

	public void setStartDate(String startDate) {
		this.startDate = startDate;
	}

	public String getEndDate() {
		return endDate;
	}

	public void setEndDate(String endDate) {
		this.endDate = endDate;
	}

	public Integer getLeaseNum() {
		return leaseNum;
	}

	public void setLeaseNum(Integer leaseNum) {
		this.leaseNum = leaseNum;
	}

	public Integer getDays() {
		return days;
	}

	public void setDays(Integer days) {
		this.days = days;
	}

	public Integer getOverdueDays() {
		return overdueDays;
	}

	public void setOverdueDays(Integer overdueDays) {
		this.overdueDays = overdueDays;
	}

	public BigDecimal getOverdueAmount() {
		return overdueAmount;
	}

	public void setOverdueAmount(BigDecimal overdueAmount) {
		this.overdueAmount = overdueAmount;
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

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public Integer getIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Integer isDeleted) {
		this.isDeleted = isDeleted;
	}
}
