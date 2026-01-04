package com.gizwits.lease.activity.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author zsy
 * @since 2019-11-04
 */
@Data
public class ActivityLotteryRecordQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 物流编号
     */
	private Integer id;

	/**
	 * 用户名/
	 */
	private String nickName;

	/**
	 * 电话号码
	 */
	private String mobile;

	/**
	 * 用户id
	 */
	private Integer userId;

	/**
	 * 发货状态  0 未发货 1 已发货
	 */
	private String grantStatus;

	/**
	 * 勾选的导出记录id
	 */
	private List<Integer> ids;


}
