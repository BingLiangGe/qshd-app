package com.gizwits.lease.meituan.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author fuzball
 * @since 2019-12-26
 */
@TableName("meituan_wallet_charge_order")
public class MeituanWalletChargeOrder extends Model<MeituanWalletChargeOrder> {

    private static final long serialVersionUID = 1L;

    /**
     * 美团交易单号
     */
    @TableId("trade_no")
	private String tradeNo;
    /**
     * ⽀付单号
     */
	@TableField("payment_order_id")
	private String paymentOrderId;
	@TableField("package_id")
	private Long packageId;
    /**
     * 支付金额
     */
	private BigDecimal price;
    /**
     * 支付时间戳
     */
	@TableField("pay_time")
	private Long payTime;
    /**
     * 1 押⾦ 2 租⾦
     */
	private Integer type;
    /**
     * 城市id
     */
	@TableField("city_id")
	private Integer cityId;
    /**
     * 美团用户ID标识
     */
	@TableField("mt_driver_id")
	private String mtDriverId;
    /**
     * 骑士用户唯一ID标识
     */
	@TableField("user_id")
	private Integer userId;
    /**
     * 订单推送创建时间
     */
	private Date ctime;
    /**
     * 订单更新时间
     */
	private Date utime;
    /**
     * 订单支付状态
     */
	private Integer status;
	/**
	 * 是否重复支付标识
	 */
	@TableField("is_repeat_payment")
	private Integer isRepeatPayment;


	public String getTradeNo() {
		return tradeNo;
	}

	public void setTradeNo(String tradeNo) {
		this.tradeNo = tradeNo;
	}

	public String getPaymentOrderId() {
		return paymentOrderId;
	}

	public void setPaymentOrderId(String paymentOrderId) {
		this.paymentOrderId = paymentOrderId;
	}

	public Long getPackageId() {
		return packageId;
	}

	public void setPackageId(Long packageId) {
		this.packageId = packageId;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public Long getPayTime() {
		return payTime;
	}

	public void setPayTime(Long payTime) {
		this.payTime = payTime;
	}

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public Integer getCityId() {
		return cityId;
	}

	public void setCityId(Integer cityId) {
		this.cityId = cityId;
	}

	public String getMtDriverId() {
		return mtDriverId;
	}

	public void setMtDriverId(String mtDriverId) {
		this.mtDriverId = mtDriverId;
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

	public Integer getIsRepeatPayment() {
		return isRepeatPayment;
	}

	public void setIsRepeatPayment(Integer isRepeatPayment) {
		this.isRepeatPayment = isRepeatPayment;
	}

	@Override
	protected Serializable pkVal() {
		return this.tradeNo;
	}

}
