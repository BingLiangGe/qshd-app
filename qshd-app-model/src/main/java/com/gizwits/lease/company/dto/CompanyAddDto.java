package com.gizwits.lease.company.dto;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.enums.IdType;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 添加企业信息
 * </p>
 *
 * @author fuzball
 * @since 2018-09-03
 */
public class CompanyAddDto implements Serializable{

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
     * 后台系统用户ID
     */
	@NotNull
	private Integer sysUserId;
	private Date ctime;
	private Date utime;
    /**
     * 是否删除
     */
	private Boolean isDeleted;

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
}
