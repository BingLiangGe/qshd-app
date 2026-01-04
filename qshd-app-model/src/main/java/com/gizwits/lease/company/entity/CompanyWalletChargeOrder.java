package com.gizwits.lease.company.entity;

import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 企业钱包充值提现表
 * </p>
 *
 * @author fuzball
 * @since 2018-09-25
 */
@TableName("company_wallet_charge_order")
public class CompanyWalletChargeOrder extends Model<CompanyWalletChargeOrder> {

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
     * 操作金额   操作总金额 = fee + discountMoney
     */
	private Double fee;
    /**
     *  余额
     */
	private Double balance;
    /**
     * 充值状态：1：创建，2：支付中，3：支付完成，4：支付失败，5：订单完成，6：订单失败 7:扣除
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
     * 赠送金额
     */
	@TableField("discount_money")
	private Double discountMoney;
    /**
     * 用户ID
     */
	@TableField("user_id")
	private Integer userId;
    /**
     * 企业id
     */
	@TableField("company_id")
	private Integer companyId;
    /**
     * 省
     */
	private String province;
    /**
     * 市
     */
	private String city;

	/**
	 * 系统管理账号id（操作人id）
	 */
	private Integer sysUserId;

	/**
	 * 系统管理账号名称（操作人名称）
	 */
	private String sysUserName;

	/**
	 * 系统管理操作时间(操作时间)
	 */
	private Date sysUtime;

	/**
	 * 服务类型  1 单电 2 双电
	 */
	@TableField("service_type")
	private Integer serviceType;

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

	public Integer getCompanyId() {
		return companyId;
	}

	public void setCompanyId(Integer companyId) {
		this.companyId = companyId;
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
		return this.chargeOrderNo;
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

	public Date getSysUtime() {
		return sysUtime;
	}

	public void setSysUtime(Date sysUtime) {
		this.sysUtime = sysUtime;
	}

	public Integer getServiceType() {
		return serviceType;
	}

	public void setServiceType(Integer serviceType) {
		this.serviceType = serviceType;
	}
}
