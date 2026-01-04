package com.gizwits.lease.station.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 站长用户
 * </p>
 *
 * @author zsy
 * @since 2019-05-24
 */
public class StationUserApprovalDto {

	public static final Integer AGREE = 1;   // 同意
	public static final Integer REFUSE = 2;  // 拒绝

    /**
     * 手机号
     */
	private String mobile;
	/**
	 * 审核状态 1 同意 2 拒绝
	 */
	private Integer status;

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}
}
