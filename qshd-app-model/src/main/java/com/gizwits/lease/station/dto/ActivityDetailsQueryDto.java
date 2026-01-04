package com.gizwits.lease.station.dto;

import java.math.BigDecimal;

/**
 * <p>
 * 站长数据
 * </p>
 *
 * @author zsy
 * @since 2019-05-25
 */
public class ActivityDetailsQueryDto {

	/** 操作类型 1 已邀请 2 已缴费 3 已返券 4 已失效 */
	private Integer type;


	/** 活动id */
	private Integer activityId;

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public Integer getActivityId() {
		return activityId;
	}

	public void setActivityId(Integer activityId) {
		this.activityId = activityId;
	}
}
