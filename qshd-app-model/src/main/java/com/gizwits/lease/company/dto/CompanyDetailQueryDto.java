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
public class CompanyDetailQueryDto implements Serializable{

	private Integer companyId;

	public Integer getCompanyId() {
		return companyId;
	}

	public void setCompanyId(Integer companyId) {
		this.companyId = companyId;
	}
}
