package com.gizwits.lease.activity.dto;

import lombok.Data;

import java.util.Date;

/**
 * @author zsy
 * @since 2019-11-04
 */
@Data
public class ImportLogisticsNumberDto {

    /**
     * 物流编号
     */
	private String logisticsNumber;
	/**
	 * 电话号码
	 */
	private Integer userId;

	/**
	 * 发货状态   0 未发货  1 已发货
	 */
	private Object grantStatus;

}
