package com.gizwits.lease.company.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 企业钱包操作记录表
 * </p>
 *
 * @author fuzball
 * @since 2018-09-25
 */
@TableName("company_wallet_use_record")
public class CompanyWalletUseRecord extends Model<CompanyWalletUseRecord> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键,自增长
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 交易号
     */
	@TableField("trade_no")
	private String tradeNo;
    /**
     * 添加时间
     */
	private Date ctime;
    /**
     * 更新时间
     */
	private Date utime;
    /**
     * 钱包类型，1，余额，2，押金
     */
	@TableField("wallet_type")
	private Integer walletType;
    /**
     * 钱包名称,枚举中获取值
     */
	@TableField("wallet_name")
	private String walletName;
    /**
     * 操作金额  操作总金额 = fee + discountMoney
     */
	private Double fee;
    /**
     *  余额
     */
	private Double balance;
    /**
     * 操作类型：1,充值，2,消费
     */
	@TableField("operation_type")
	private Integer operationType;
    /**
     * 所属用户
     */
	private String username;
    /**
     * 用户id
     */
	@TableField("user_id")
	private Integer userId;
    /**
     * 企业id
     */
	@TableField("company_id")
	private Integer companyId;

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
	 * 赠送金额
	 */
	@TableField("discount_money")
	private Double discountMoney;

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

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getTradeNo() {
		return tradeNo;
	}

	public void setTradeNo(String tradeNo) {
		this.tradeNo = tradeNo;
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

	public String getWalletName() {
		return walletName;
	}

	public void setWalletName(String walletName) {
		this.walletName = walletName;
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

	public Integer getOperationType() {
		return operationType;
	}

	public void setOperationType(Integer operationType) {
		this.operationType = operationType;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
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

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

	public Double getDiscountMoney() {
		return discountMoney;
	}

	public void setDiscountMoney(Double discountMoney) {
		this.discountMoney = discountMoney;
	}
}
