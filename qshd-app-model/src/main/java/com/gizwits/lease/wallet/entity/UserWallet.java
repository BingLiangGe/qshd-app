package com.gizwits.lease.wallet.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 用户钱包表
 * </p>
 *
 * @author yinhui
 * @since 2017-07-28
 */
@TableName("user_wallet")
public class UserWallet extends Model<UserWallet> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键,自增长
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 添加时间
     */
	@JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
	private Date ctime;
    /**
     * 更新时间
     */
	private Date utime;
    /**
     * 钱包ID,枚举中获取值
     */
	@TableField("wallet_type")
	private Integer walletType;
    /**
     * 钱包名称,枚举中获取值
     */
	@TableField("wallet_name")
	private String walletName;
    /**
     * 钱数
     */
	private Double money;
	/**
	 * 逾期钱数
	 */
	@TableField("overdue_money")
	private Double overdueMoney;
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
	 * 运营商id，只针对押金钱包
	 */
	@TableField("sys_user_id")
	private Integer sysUserId;
	/**
	 * 省
	 */
	private String province;
	/**
	 * 市
	 */
	private String city;

	/**
	 * 绑定企业id
	 */
	@TableField("company_id")
	private Integer companyId;
	/**
	 * 绑定企业名称
	 */
	@TableField("company_name")
	private String companyName;

	/**
	 *服务类型  1 单电  2  双电
	 */
	@TableField("service_type")
	private Integer serviceType;

	/**
	 * 美团标识
	 */
	@TableField("mt_driver_id")
	private String mtDriverId;


	/**
	 * 是否免押  0 不免押金  1 免押金
	 */
	private Integer free;


	/**
	 * 押金类型（0=自费，1=代缴，2=延押）
	 *
	 * @Author 胡剑波（Bruce）
	 * @Date  2020/06/19 14:07
	 **/
	@TableField("deposit_type")
	private Integer depositType;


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

	public Integer getId() {return id;}

	public void setId(Integer id) {
		this.id = id;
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

	public Integer getWalletType() {return walletType;}

	public void setWalletType(Integer walletType) {this.walletType = walletType;}

	public String getWalletName() {
		return walletName;
	}

	public void setWalletName(String walletName) {
		this.walletName = walletName;
	}

	public Double getMoney() {
		return money;
	}

	public void setMoney(Double money) {
		this.money = money;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public Integer getUserId() { return userId; }

	public void setUserId(Integer userId) { this.userId = userId; }

	public Integer getSysUserId() { return sysUserId; }

	public void setSysUserId(Integer sysUserId) { this.sysUserId = sysUserId; }

	@Override
	protected Serializable pkVal() {
		return this.id;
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

	public Integer getServiceType() {
		return serviceType;
	}

	public void setServiceType(Integer serviceType) {
		this.serviceType = serviceType;
	}

	public String getMtDriverId() {
		return mtDriverId;
	}

	public void setMtDriverId(String mtDriverId) {
		this.mtDriverId = mtDriverId;
	}

	public Integer getFree() {
		return free;
	}

	public void setFree(Integer free) {
		this.free = free;
	}

	public Double getOverdueMoney() {
		return overdueMoney;
	}

	public void setOverdueMoney(Double overdueMoney) {
		this.overdueMoney = overdueMoney;
	}

	public Integer getDepositType() {
		return depositType;
	}

	public void setDepositType(Integer depositType) {
		this.depositType = depositType;
	}
}
