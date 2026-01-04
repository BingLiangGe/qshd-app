package com.gizwits.lease.company.dto;

import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 添加企业员工
 * </p>
 *
 * @author fuzball
 * @since 2018-09-03
 */
public class CompanyUserAddDto implements Serializable{

    /**
     * 企业ID
     */
	private Integer companyId;
    /**
     * 用户手机号
     */

	private String userMobile;
	/**
	 * 用户ID
	 */
	private Integer userId;
	/**
	 * 备注
	 */
	private String remark;

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public Integer getCompanyId() {
		return companyId;
	}

	public void setCompanyId(Integer companyId) {
		this.companyId = companyId;
	}

	public String getUserMobile() {
		return userMobile;
	}

	public void setUserMobile(String userMobile) {
		this.userMobile = userMobile;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}
}
