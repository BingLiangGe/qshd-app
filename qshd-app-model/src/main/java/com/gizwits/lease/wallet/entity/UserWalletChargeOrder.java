package com.gizwits.lease.wallet.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;

import java.io.Serializable;
import java.util.Date;


/**
 * <p>
 * 用户钱包充值单表
 * </p>
 *
 * @author fuzball
 * @since 2020-05-27
 */
@TableName("user_wallet_charge_order")
public class UserWalletChargeOrder extends Model<UserWalletChargeOrder> {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键,充值单号
	 */
	@TableId("charge_order_no")
	private String chargeOrderNo;
	/**
	 * 添加时间
	 */
	private Date ctime;
	/**
	 * 更新时间
	 */
	private Date utime;
	/**
	 * 钱包ID
	 */
	@TableField("wallet_type")
	private Integer walletType;
	/**
	 * 操作金额
	 */
	private Double fee;
	/**
	 *  余额
	 */
	private Double balance;
	/**
	 * 充值状态：1：创建，2：支付中，3：支付完成，4：支付失败，5：订单完成，6：订单失败
	 */
	private Integer status;
	/**
	 * 所属用户
	 */
	private String username;
	@TableField("wallet_name")
	private String walletName;
	@TableField("pay_time")
	private Date payTime;
	@TableField("pay_type")
	private Integer payType;
	/**
	 * 用户的充值赠送金额,此部分的金额说明money中有多少金额是优惠金额
	 */
	@TableField("discount_money")
	private Double discountMoney;
	/**
	 * 用户id
	 */
	@TableField("user_id")
	private Integer userId;
	/**
	 * 省
	 */
	private String province;
	/**
	 * 市
	 */
	private String city;
	/**
	 * 月卡天数
	 */
	@TableField("package_nums")
	private Integer packageNums;
	/**
	 * 月卡单位
	 */
	@TableField("package_unit")
	private String packageUnit;
	/**
	 * 绑定的柜子
	 */
	@TableField("bind_cabinet_sno")
	private String bindCabinetSno;
	/**
	 * 活动名称
	 */
	@TableField("activity_name")
	private String activityName;
	/**
	 * 优惠券SN兑换码
	 */
	@TableField("coupon_key")
	private String couponKey;
	/**
	 * 退款成功或失败原因
	 */
	private String remake;
	/**
	 * 退款状态code:SUCCESS/FAIL
	 */
	@TableField("result_code")
	private String resultCode;
	/**
	 * 退款理由
	 */
	private String reason;
	/**
	 * 退款时间
	 */
	@TableField("refund_time")
	private Date refundTime;
	/**
	 * 能否退款，默认为1 true 可退款，不可退款标识为 0 false
	 */
	@TableField("is_refund")
	private Boolean isrefund;

	/**
	 * 优惠券ID
	 */
	@TableField("coupon_id")
	private Integer couponId;
	/**
	 * 服务类型 0 单电  1 双电
	 */
	@TableField("service_type")
	private Integer serviceType;
	/**
	 * 美团订单号
	 */
	@TableField("mt_trade_no")
	private String mtTradeNo;
	/**
	 * 退款金额
	 */
	@TableField("refund_fee")
	private Double refundFee;
	/**
	 * 逾期天数
	 */
	@TableField("overdue_day")
	private Integer overdueDay;
	/**
	 * 买一送一活动ID
	 */
	@TableField("buy_one_active_id")
	private Integer buyOneActiveId;
	/**
	 * 赠送订单号
	 */
	@TableField("give_charge_order_no")
	private String giveChargeOrderNo;


	public String getChargeOrderNo() {
		return chargeOrderNo;
	}

	public void setChargeOrderNo(String chargeOrderNo) {
		this.chargeOrderNo = chargeOrderNo;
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

	public Integer getWalletType() {
		return walletType;
	}

	public void setWalletType(Integer walletType) {
		this.walletType = walletType;
	}

	public Double getFee() {
		return fee;
	}

	public void setFee(Double fee) {
		this.fee = fee;
	}

	public Double getBalance() {
		return balance;
	}

	public void setBalance(Double balance) {
		this.balance = balance;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getWalletName() {
		return walletName;
	}

	public void setWalletName(String walletName) {
		this.walletName = walletName;
	}

	public Date getPayTime() {
		return payTime;
	}

	public void setPayTime(Date payTime) {
		this.payTime = payTime;
	}

	public Integer getPayType() {
		return payType;
	}

	public void setPayType(Integer payType) {
		this.payType = payType;
	}

	public Double getDiscountMoney() {
		return discountMoney;
	}

	public void setDiscountMoney(Double discountMoney) {
		this.discountMoney = discountMoney;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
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

	public Integer getPackageNums() {
		return packageNums;
	}

	public void setPackageNums(Integer packageNums) {
		this.packageNums = packageNums;
	}

	public String getPackageUnit() {
		return packageUnit;
	}

	public void setPackageUnit(String packageUnit) {
		this.packageUnit = packageUnit;
	}

	public String getBindCabinetSno() {
		return bindCabinetSno;
	}

	public void setBindCabinetSno(String bindCabinetSno) {
		this.bindCabinetSno = bindCabinetSno;
	}

	public String getActivityName() {
		return activityName;
	}

	public void setActivityName(String activityName) {
		this.activityName = activityName;
	}

	public String getCouponKey() {
		return couponKey;
	}

	public void setCouponKey(String couponKey) {
		this.couponKey = couponKey;
	}

	public String getRemake() {
		return remake;
	}

	public void setRemake(String remake) {
		this.remake = remake;
	}

	public String getResultCode() {
		return resultCode;
	}

	public void setResultCode(String resultCode) {
		this.resultCode = resultCode;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}
	public Boolean getIsrefund() {
		return isrefund;
	}

	public void setIsrefund(Boolean isrefund) {
		this.isrefund = isrefund;
	}

	public Date getRefundTime() {
		return refundTime;
	}

	public void setRefundTime(Date refundTime) {
		this.refundTime = refundTime;
	}


	public Integer getCouponId() {
		return couponId;
	}

	public void setCouponId(Integer couponId) {
		this.couponId = couponId;
	}

	public Integer getServiceType() {
		return serviceType;
	}

	public void setServiceType(Integer serviceType) {
		this.serviceType = serviceType;
	}

	public String getMtTradeNo() {
		return mtTradeNo;
	}

	public void setMtTradeNo(String mtTradeNo) {
		this.mtTradeNo = mtTradeNo;
	}

	public Double getRefundFee() {
		return refundFee;
	}

	public void setRefundFee(Double refundFee) {
		this.refundFee = refundFee;
	}

	public Integer getOverdueDay() {
		return overdueDay;
	}

	public void setOverdueDay(Integer overdueDay) {
		this.overdueDay = overdueDay;
	}

	public Integer getBuyOneActiveId() {
		return buyOneActiveId;
	}

	public void setBuyOneActiveId(Integer buyOneActiveId) {
		this.buyOneActiveId = buyOneActiveId;
	}

	public String getGiveChargeOrderNo() {
		return giveChargeOrderNo;
	}

	public void setGiveChargeOrderNo(String giveChargeOrderNo) {
		this.giveChargeOrderNo = giveChargeOrderNo;
	}

	@Override
	protected Serializable pkVal() {
		return this.chargeOrderNo;
	}

}
