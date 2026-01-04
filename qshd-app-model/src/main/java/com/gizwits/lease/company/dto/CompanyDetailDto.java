package com.gizwits.lease.company.dto;

import org.hibernate.validator.constraints.NotBlank;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 企业详细信息
 * </p>
 *
 * @author fuzball
 * @since 2018-09-03
 */
public class CompanyDetailDto implements Serializable{

	//企业人数
	private Integer usercount;
    //企业已缴押金人数
    private Integer userDepositcount;
	//账户总额 = 可用余额+冻结余额
	private BigDecimal moneytotal;
	/**
	 * 可用余额
	 */
	private BigDecimal balance;
	/**
     * 保证金
	 */
	private BigDecimal moneyfrozen;
    /**
     * 企业名称
     */
	@NotBlank
	private String companyName;
    /**
     * 企业联系人
     */
	@NotBlank
	private String companyUsername;
    /**
     * 企业联系方式
     */
	@NotBlank
	private String companyMobile;
    /**
     * 省份
     */
	@NotBlank
	private String province;
    /**
     * 城市
     */
	@NotBlank
	private String city;
    /**
     * 详细地址
     */
	private String address;
    /**
     * 后台系统用户ID
     */
	@NotBlank
	private Integer sysUserId;
	private Date ctime;
	private Date utime;
    /**
     * 是否删除
     */
	private Boolean isDeleted;

    /**
     * 企业员工单人押金金额
     */
    private BigDecimal depositSingle;
    /**
     * 押金总人数
     */
    private Integer depositUserNum;

    /**
     * 电池丢失，单次扣除保证金金额
     */
	private BigDecimal loseDeduction;
    /**
     * 最低保证金金额
     */
    private BigDecimal depositMininum;

	/**
	 *  不可退余额
	 */
	private BigDecimal irreversibleBalance;

	public String getCompanyName() {
		return companyName;
	}

	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}

	public String getCompanyUsername() {
		return companyUsername;
	}

	public void setCompanyUsername(String companyUsername) {
		this.companyUsername = companyUsername;
	}

	public String getCompanyMobile() {
		return companyMobile;
	}

	public void setCompanyMobile(String companyMobile) {
		this.companyMobile = companyMobile;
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

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public Integer getSysUserId() {
		return sysUserId;
	}

	public void setSysUserId(Integer sysUserId) {
		this.sysUserId = sysUserId;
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

	public Boolean isIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Boolean isDeleted) {
		this.isDeleted = isDeleted;
	}

	public Integer getUsercount() {
		return usercount;
	}

	public void setUsercount(Integer usercount) {
		this.usercount = usercount;
	}

	public BigDecimal getMoneytotal() {
		return moneytotal;
	}

	public void setMoneytotal(BigDecimal moneytotal) {
		this.moneytotal = moneytotal;
	}

	public BigDecimal getBalance() {
		return balance;
	}

	public void setBalance(BigDecimal balance) {
		this.balance = balance;
	}

	public BigDecimal getMoneyfrozen() {
		return moneyfrozen;
	}

    public void setMoneyfrozen(BigDecimal moneyfrozen) {
        this.moneyfrozen = moneyfrozen;
    }

    public BigDecimal getDepositSingle() {
        return depositSingle;
    }

    public void setDepositSingle(BigDecimal depositSingle) {
        this.depositSingle = depositSingle;
    }

    public Integer getDepositUserNum() {
        return depositUserNum;
    }

    public void setDepositUserNum(Integer depositUserNum) {
        this.depositUserNum = depositUserNum;
    }

    public BigDecimal getDepositMininum() {
        return depositMininum;
    }

    public void setDepositMininum(BigDecimal depositMininum) {
        this.depositMininum = depositMininum;
    }

    public Integer getUserDepositcount() {
        return userDepositcount;
    }

    public void setUserDepositcount(Integer userDepositcount) {
        this.userDepositcount = userDepositcount;
    }

	public Boolean getDeleted() {
		return isDeleted;
	}

	public void setDeleted(Boolean deleted) {
		isDeleted = deleted;
	}

	public BigDecimal getIrreversibleBalance() {
		return irreversibleBalance;
	}

	public void setIrreversibleBalance(BigDecimal irreversibleBalance) {
		this.irreversibleBalance = irreversibleBalance;
	}

	public BigDecimal getLoseDeduction() {
		return loseDeduction;
	}

	public void setLoseDeduction(BigDecimal loseDeduction) {
		this.loseDeduction = loseDeduction;
	}
}
