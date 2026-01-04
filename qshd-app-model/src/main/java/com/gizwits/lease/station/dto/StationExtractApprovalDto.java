package com.gizwits.lease.station.dto;

/**
 * <p>
 * 站长用户
 * </p>
 *
 * @author zsy
 * @since 2019-05-24
 */
public class StationExtractApprovalDto {

	public static final Integer AGREE = 1;   // 同意
	public static final Integer REFUSE = 2;  // 拒绝

    /**
     * 提现id
     */
	private String id;
	/**
	 * 审核状态 1 同意 2 拒绝
	 */
	private Integer status;

	/**
	 * 拒绝的原因
	 */
	private String refuseReason;

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getRefuseReason() {
		return refuseReason;
	}

	public void setRefuseReason(String refuseReason) {
		this.refuseReason = refuseReason;
	}
}
