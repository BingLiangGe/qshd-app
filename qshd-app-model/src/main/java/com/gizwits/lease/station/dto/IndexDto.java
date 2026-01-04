package com.gizwits.lease.station.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 注册
 * </p>
 *
 * @author zsy
 * @since 2019-05-25
 */
public class IndexDto {

	/** 活动总返利 */
	private BigDecimal totalRebate;

	/** 提现按钮的状态 true 可用 false 不可用 */
	private Boolean tipButtonStatus;

	/** 是否提现过 true 已经提现过 false 未提现 */
	private Boolean useStatus;

	public BigDecimal getTotalRebate() {
		return totalRebate;
	}

	public void setTotalRebate(BigDecimal totalRebate) {
		this.totalRebate = totalRebate;
	}

	public Boolean getTipButtonStatus() {
		return tipButtonStatus;
	}

	public void setTipButtonStatus(Boolean tipButtonStatus) {
		this.tipButtonStatus = tipButtonStatus;
	}

	public Boolean getUseStatus() {
		return useStatus;
	}

	public void setUseStatus(Boolean useStatus) {
		this.useStatus = useStatus;
	}
}
