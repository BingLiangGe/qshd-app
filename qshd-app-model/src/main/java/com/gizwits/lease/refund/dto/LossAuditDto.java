package com.gizwits.lease.refund.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * <p>
 * 电池丢失找回退款审核填写的数据
 * </p>
 *
 * @author fuzball
 * @since 2019-07-18
 */
@Data
public class LossAuditDto {
	@NotNull
	private Integer id;
    /**
     * 状态：1待审核，2审核通过，3审核不通过，4已退款
     */
    @NotNull
	private Integer status;

	/**
	 * 审核原因
	 */
	@NotNull
	private String auditReason;
	/**
	 * 最终退款金额，押金或者保证金
	 */
	@Min(value = 0)
	private BigDecimal finalRefundFee;
	/**
	 * 退回企业余额，则不生成券。
	 */
	@Min(value = 0)
	private BigDecimal companyFee;
	/**
	 * 退款月卡天数，自动生成对应的券给用户，默认0则不生成
	 */
	@Min(value = 0)
	private Integer cardDay;

	/**
	 * 用户id
	 */
	private Integer userId;
	/**
	 * 用户手机号
	 */
	private String userMobile;
	/**
	 * 用户昵称
	 */
	private String userNickname;
	/**
	 * 用户真实姓名
	 */
	private String userRealName;
	/**
	 * 退款原因
	 */
	private String refundReason;
}
