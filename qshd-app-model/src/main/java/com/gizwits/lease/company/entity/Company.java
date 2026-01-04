package com.gizwits.lease.company.entity;

import com.baomidou.mybatisplus.enums.IdType;

import java.math.BigDecimal;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author fuzball
 * @since 2018-09-03
 */
public class Company extends Model<Company> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 企业名称
     */
	@TableField("company_name")
	private String companyName;
    /**
     * 企业联系人
     */
	@TableField("company_username")
	private String companyUsername;
    /**
     * 企业联系方式
     */
	@TableField("company_mobile")
	private String companyMobile;


    /**
     * 省份
     */
	private String province;
    /**
     * 城市
     */
	private String city;
    /**
     * 详细地址
     */
	private String address;
    /**
     * 后台系统用户ID
     */
	@TableField("sys_user_id")
	private Integer sysUserId;
	private Date ctime;
	private Date utime;
    /**
     * 是否删除
     */
	@TableField("is_deleted")
	private Boolean isDeleted;

	/**
	 * 企业用户退租金的时候计算日单价使用
	 */
	@TableField("daily_price")
	private Double dailyPrice;

	/**
	 * 按天收费的阈值，超过这个天数之后用户退租直接扣除月卡费用
	 */
	@TableField("day_flag")
	private Integer dayFlag;
    /**
     * 企业员工单人押金金额
     */
    @TableField("deposit_single")
    private BigDecimal depositSingle;
    /**
     * 押金总人数
     */
    @TableField("deposit_user_num")
    private Integer depositUserNum;
    /**
     * 最低保证金金额
     */
    @TableField("deposit_mininum")
    private BigDecimal depositMininum;

	/** 新的电池丢失扣除金额 */
	@TableField("lose_deduction")
	private BigDecimal loseDeduction;

	/**
	 * 月卡退款类型 0 不可退 1 可退款
	 */
	@TableField("refund_type")
	private Integer refundType;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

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

	public void setDailyPrice(Double dailyPrice) {
		this.dailyPrice = dailyPrice;
	}


	public Double getDailyPrice() {
		return dailyPrice;
	}

	public void setDayFlag(Integer dayFlag) {
		this.dayFlag = dayFlag;
	}

	public Integer getDayFlag() {
		return dayFlag;
	}

	@Override
    protected Serializable pkVal() {
        return this.id;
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

	public Boolean getDeleted() {
		return isDeleted;
	}

	public void setDeleted(Boolean deleted) {
		isDeleted = deleted;
	}

	public BigDecimal getLoseDeduction() {
		return loseDeduction;
	}

	public void setLoseDeduction(BigDecimal loseDeduction) {
		this.loseDeduction = loseDeduction;
	}

	public Integer getRefundType() {
		return refundType;
	}

	public void setRefundType(Integer refundType) {
		this.refundType = refundType;
	}
}
