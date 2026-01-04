package com.gizwits.lease.leasecar.vo;

import java.math.BigDecimal;

/**
 * 车电租赁合约表
 *
 * @author Bruce
 * @email tiancaiboshuai@163.com
 * @date 2020-08-10 10:38:37
 */
public class LeaseCarContractVO {

	/**
	 * 租约编号
	 */
	private String contractNo;

	/**
	 * 所属商家ID
	 */
	private Integer shopId;

	/**
	 * 站点ID
	 */
	private Integer siteId;
	/** 站点详情 */
	private LeaseCarShopSiteVO siteInfo;


	/**
	 * 车辆型号ID
	 */
	private Integer carId;
	/** 车辆详情 */
	private LeaseCarModelVO carModelInfo;

	/**
	 * 绑定的车架号
	 */
	private String carNo;

	/**
	 * 车牌
	 */
	private String carLicense;

	/**
	 * 租约开始时间
	 */
	private String startDate;

	/**
	 * 租约结束时间
	 */
	private String endDate;

	/**
	 * 租约月数
	 */
	private Integer leaseNum;

	/**
	 * 租约天数
	 */
	private Integer days;

	/**
	 * 逾期天数
	 */
	private Integer overdueDays;

	/**
	 * 逾期金额（逾期单价 * 逾期天数）
	 */
	private BigDecimal overdueAmount;

	/**
	 * 状态（0:待绑定车辆、 1:服务中、 2：租约结束、3、已退款）默认0
	 */
	private Integer status;


	public LeaseCarShopSiteVO getSiteInfo() {
		return siteInfo;
	}

	public void setSiteInfo(LeaseCarShopSiteVO siteInfo) {
		this.siteInfo = siteInfo;
	}

	public LeaseCarModelVO getCarModelInfo() {
		return carModelInfo;
	}

	public void setCarModelInfo(LeaseCarModelVO carModelInfo) {
		this.carModelInfo = carModelInfo;
	}

	public String getContractNo() {
		return contractNo;
	}

	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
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

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

}
