package com.gizwits.lease.leasecar.entity;

import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 车电租赁订单表
 *
 * @author Bruce
 * @email tiancaiboshuai@163.com
 * @date 2020-08-10 10:46:38
 */
@TableName("lease_car_order")
public class LeaseCarOrder implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 *
	 */
	@TableId("order_no")
	private String orderNo;

	/**
	 * 订单类型（0=首租、1=续租）
	 */
	@TableField("order_type")
	private Integer orderType;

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
	 * 下单用户ID
	 */
	@TableField("user_id")
	private Integer userId;

	/**
	 * 支付金额（租/押金 + 月卡）
	 */
	@TableField("pay_amount")
	private BigDecimal payAmount;

	/**
	 * 租金
	 */
	@TableField("rent")
	private BigDecimal rent;

	/**
	 * 押金
	 */
	@TableField("deposit")
	private BigDecimal deposit;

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


	/**
	 * 月卡金额
	 */
	@TableField("time_package_amount")
	private BigDecimal timePackageAmount;

	/**
	 * 所属省
	 */
	@TableField("province")
	private String province;

	/**
	 * 所属市
	 */
	@TableField("city")
	private String city;

	/**
	 * 租约月数（租几个月）
	 */
	@TableField("lease_num")
	private Integer leaseNum;

	/**
	 * 租约天数
	 */
	@TableField("days")
	private Integer days;

	/**
	 * 配送方式（0=自提，1=快递， 2=续费无需配送）
	 */
	@TableField("delivery_type")
	private Integer deliveryType;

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
	 * 状态（0:创建 1:支付中 2:支付成功 3:支付失败 4:已退款）默认0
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


	public BigDecimal getRent() {
		return rent;
	}

	public void setRent(BigDecimal rent) {
		this.rent = rent;
	}

	public BigDecimal getDeposit() {
		return deposit;
	}

	public void setDeposit(BigDecimal deposit) {
		this.deposit = deposit;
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

	public BigDecimal getTimePackageAmount() {
		return timePackageAmount;
	}

	public void setTimePackageAmount(BigDecimal timePackageAmount) {
		this.timePackageAmount = timePackageAmount;
	}

	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public Integer getOrderType() {
		return orderType;
	}

	public void setOrderType(Integer orderType) {
		this.orderType = orderType;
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

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public BigDecimal getPayAmount() {
		return payAmount;
	}

	public void setPayAmount(BigDecimal payAmount) {
		this.payAmount = payAmount;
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

	public Integer getDeliveryType() {
		return deliveryType;
	}

	public void setDeliveryType(Integer deliveryType) {
		this.deliveryType = deliveryType;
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
